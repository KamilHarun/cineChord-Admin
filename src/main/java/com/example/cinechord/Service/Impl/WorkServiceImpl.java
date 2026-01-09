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
        return workRepository.findByActiveTrueAndShowInGalleryTrue(pageable)
                .map(workMapper::toDto);
    }

    @Override
    public Page<WorkResponseDto> getArchiveWorks(Pageable pageable) {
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
        Page<Work> page = workRepository.findAllByActiveTrue(pageable); // Və ya findAll(pageable)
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

        work.setActive(true);
        work.setShowInGallery(true);

        // 2. Faylları yüklə (Əsas video DTO-nun içindən gəlir)
        handleFiles(work, request.getVideoFile(), imageFile, previewVideoFile);

        // 3. Yadda saxla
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

        // 2. Faylları yüklə
        handleFiles(work, request.getVideoFile(), imageFile, previewVideoFile);

        Work updatedWork = workRepository.save(work);
        return workMapper.toDto(updatedWork);
    }

    @Override
    @Transactional
    public WorkResponseDto deleteWork(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        work.setActive(false);
        Work savedWork = workRepository.save(work);
        return workMapper.toDto(savedWork);
    }

    // YENİLƏNMİŞ HANDLE FILES METODU
    private void handleFiles(Work work, MultipartFile mainVideo, MultipartFile image, MultipartFile previewVideo) {

        // 1. Thumbnail (Şəkil) yüklənməsi
        if (image != null && !image.isEmpty()) {
            String path = cloudinaryService.uploadFile(image);
            work.setThumbnailUrl(path);
        }

        // 2. Əsas Video (Main Video) yüklənməsi
        if (mainVideo != null && !mainVideo.isEmpty()) {
            String path = cloudinaryService.uploadFile(mainVideo);
            work.setVideoUrl(path);

            // Əgər Thumbnail yoxdursa, videodan avtomatik jpg linki düzəlt
            if (work.getThumbnailUrl() == null || work.getThumbnailUrl().isEmpty()) {
                work.setThumbnailUrl(path.replace(".mp4", ".jpg").replace(".mov", ".jpg"));
            }
        }

        // 3. Preview Video yüklənməsi
        if (previewVideo != null && !previewVideo.isEmpty()) {
            String path = cloudinaryService.uploadFile(previewVideo);
            work.setPreviewVideoUrl(path);
        }

        // 4. Əgər Preview Video yüklənməyibsə, amma Əsas Video varsa, Preview yerinə Əsas videonu yaz
        // (Bu, 'works.js' üçün vacibdir, çünki o hər iki sahəyə baxır)
        if ((work.getPreviewVideoUrl() == null || work.getPreviewVideoUrl().isEmpty())
                && work.getVideoUrl() != null && !work.getVideoUrl().isEmpty()) {
            work.setPreviewVideoUrl(work.getVideoUrl());
        }
    }
}
