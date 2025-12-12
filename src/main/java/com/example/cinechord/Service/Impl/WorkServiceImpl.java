package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.WorkMapper;
import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import com.example.cinechord.Exception.WorkNotFoundException;
import com.example.cinechord.Repository.WorkRepository;
import com.example.cinechord.Service.CloudinaryService;
import com.example.cinechord.Service.WorkService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.example.cinechord.Exception.ErrorMessage.WORK_NOT_FOUND_EXCEPTION;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkServiceImpl implements WorkService {

    private final WorkRepository workRepository;
    private final WorkMapper workMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    public Page<WorkResponseDto> getAllActiveWorks(Pageable pageable) {
        // Works Grid səhifəsi üçün (Aktiv və Qalereyada görünən)
        return workRepository.findByActiveTrueAndShowInGalleryTrue(pageable)
                .map(workMapper::toDto);
    }

    @Override
    public Page<WorkResponseDto> getArchiveWorks(Pageable pageable) {
        // Arxiv səhifəsi üçün (Sadəcə aktiv olanlar)
        return workRepository.findAllByActiveTrue(pageable)
                .map(workMapper::toDto);
    }

    @Override
    public Page<WorkResponseDto> getFeatureWorks(Pageable pageable) {
        return workRepository.findByActiveTrueAndFeaturedTrue(pageable)
                .map(workMapper::toDto);
    }

    @Override
    public Page<WorkResponseDto> getAllAdminWorks(Pageable pageable) {
        // HƏLL OLUNMUŞ DÜZƏLİŞ: findAllByActiveTrue yerinə findAllByIsActiveTrue istifadə edilir
        // Bu, Work Entity-dəki 'isActive' sahəsinə müraciəti düzəldir.
        Page<Work> page = workRepository.findAllByActiveTrue(pageable);

        page.getContent();
        List<WorkResponseDto> safeContent = page.getContent()
                .stream()
                .map(workMapper::toDto).toList();

        return new PageImpl<>(safeContent, pageable, page.getTotalElements());
    }

    @Override
    public WorkResponseDto findById(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException("İş tapılmadı ID: " + id));
        return workMapper.toDto(work);
    }



    @Override
    @Transactional
    public WorkResponseDto createWork(WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile) {
        // 1. DTO -> Entity
        Work work = workMapper.toEntity(request);

        // Default dəyərləri təyin edirik (əgər mapper etməyibsə)
        work.setActive(true);
        work.setShowInGallery(true);

        // 2. Faylları yüklə
        handleFiles(work, imageFile, previewVideoFile);

        // 3. Yadda saxla və DTO qaytar
        Work savedWork = workRepository.save(work);
        return workMapper.toDto(savedWork);
    }

    @Override
    @Transactional
    public WorkResponseDto updateWork(Long id, WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        // 1. Sahələri yenilə
        workMapper.updateEntityFromRequest(request, work);

        // 2. Yeni fayl gəlibsə, yüklə və köhnəsini əvəz et
        handleFiles(work, imageFile, previewVideoFile);

        Work updatedWork = workRepository.save(work);
        return workMapper.toDto(updatedWork);
    }

    @Override
    @Transactional
    public WorkResponseDto deleteWork(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        work.setActive(false); // Soft Delete - Qeyri-aktiv
        Work savedWork = workRepository.save(work);

        return workMapper.toDto(savedWork);
    }

    private void handleFiles(Work work, MultipartFile image, MultipartFile video) {
        // Şəkil yüklənməsi
        if (image != null && !image.isEmpty()) {
            String path = cloudinaryService.uploadFile(image);
            work.setThumbnailUrl(path);
        }

        // Video yüklənməsi
        if (video != null && !video.isEmpty()) {
            String path = cloudinaryService.uploadFile(video);

            // 1. Preview videosu kimi təyin et
            work.setPreviewVideoUrl(path);

            // 2. ƏLAVƏ: Əgər əsas video URL boşdursa, onu da bu video ilə doldur.
            // (Çünki admin paneldən adətən tək bir video faylı gəlir)
            if (work.getVideoUrl() == null || work.getVideoUrl().isEmpty()) {
                work.setVideoUrl(path);
            }
        }
    }
}