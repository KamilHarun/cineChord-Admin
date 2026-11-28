package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.RestPage;
import com.example.cinechord.Mapper.WorkMapper;
import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import com.example.cinechord.Exception.WorkNotFoundException;
import com.example.cinechord.Repository.WorkRepository;
import com.example.cinechord.Service.CloudinaryService;
import com.example.cinechord.Service.R2Service;
import com.example.cinechord.Service.WorkService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.example.cinechord.Enum.ErrorMessage.WORK_NOT_FOUND_EXCEPTION;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkServiceImpl implements WorkService {

    private final WorkRepository workRepository;
    private final WorkMapper workMapper;
    private final CloudinaryService cloudinaryService;
    private final R2Service r2Service;

    // ===================== PUBLIC (CACHE) =====================

    @Override
    @Cacheable(value = "works",
            key = "'gallery:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort")
    public Page<WorkResponseDto> getAllActiveWorks(Pageable pageable) {
        Page<WorkResponseDto> page = workRepository
                .findByActiveTrueAndShowInGalleryTrue(pageable)
                .map(workMapper::toDto);
        return new RestPage<>(page.getContent(), pageable, page.getTotalElements());
    }

    @Override
    @Cacheable(value = "works",
            key = "'featured:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort")
    public Page<WorkResponseDto> getFeatureWorks(Pageable pageable) {
        Page<WorkResponseDto> page = workRepository
                .findByActiveTrueAndFeaturedTrue(pageable)
                .map(workMapper::toDto);
        return new RestPage<>(page.getContent(), pageable, page.getTotalElements());
    }

    @Override
    @Cacheable(value = "works", key = "'id:' + #id")
    public WorkResponseDto findById(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException("İş tapılmadı ID: " + id));
        return workMapper.toDto(work);
    }

    // ===================== CACHE YOX =====================

    @Override
    public List<WorkResponseDto> getArchiveWorks() {
        return workRepository.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")).stream()
                .map(workMapper::toDto)
                .toList();
    }

    @Override
    public Page<WorkResponseDto> getAllAdminWorks(Pageable pageable) {
        Page<Work> page = workRepository.findAllByActiveTrue(pageable);
        List<WorkResponseDto> safeContent = page.getContent()
                .stream()
                .map(workMapper::toDto).toList();
        return new PageImpl<>(safeContent, pageable, page.getTotalElements());
    }

    // ===================== YAZMA (EVICT) =====================

    @Override
    @Transactional
    @CacheEvict(value = "works", allEntries = true)
    public WorkResponseDto createWork(
            WorkRequestDto request,
            MultipartFile imageFile,
            MultipartFile previewVideoFile
    ) {
        // Increase the order of all existing works
        workRepository.increaseAllSortOrders();

        // Create the new work
        Work work = workMapper.toEntity(request);

        // The newly created work always comes first
        work.setSortOrder(1);
        work.setActive(true);
        work.setShowInGallery(true);

        // Handle image and preview video uploads
        handleFiles(work, imageFile, previewVideoFile);

        // Save the new work
        return workMapper.toDto(workRepository.save(work));
    }

    @Override
    @Transactional
    @CacheEvict(value = "works", allEntries = true)
    public WorkResponseDto updateWork(Long id, WorkRequestDto request,
                                      MultipartFile imageFile, MultipartFile previewVideoFile) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        // Köhnə video linkini saxlayırıq (əgər dəyişibsə silmək üçün)
        String oldVideoUrl = work.getVideoUrl();

        // 1. Sahələri yenilə
        workMapper.updateEntityFromRequest(request, work);

        // 2. Əgər yeni R2 linki gəlibsə və köhnə fərqlidirsə, köhnəni R2-dən sil
        if (oldVideoUrl != null
                && request.getVideoUrl() != null
                && !oldVideoUrl.equals(request.getVideoUrl())
                && oldVideoUrl.contains("r2")) {

            r2Service.deleteVideo(oldVideoUrl);
        }

        // 3. Şəkil və Preview yüklənməsi
        handleFiles(work, imageFile, previewVideoFile);

        Work updatedWork = workRepository.save(work);
        return workMapper.toDto(updatedWork);
    }

    @Override
    @Transactional
    @CacheEvict(value = "works", allEntries = true)
    public WorkResponseDto deleteWork(Long id) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        // Real silmə etmək istəyirsənsə R2-dən də silməlisən:
        // r2Service.deleteVideo(work.getVideoUrl());

        work.setActive(false);
        return workMapper.toDto(workRepository.save(work));
    }

    // ===================== HELPER =====================

    private void handleFiles(Work work, MultipartFile image, MultipartFile previewVideo) {

        // 1. Thumbnail (Şəkil) - Cloudinary-ə
        if (image != null && !image.isEmpty()) {
            if (work.getThumbnailUrl() != null) cloudinaryService.deleteFile(work.getThumbnailUrl());

            String path = cloudinaryService.uploadFile(image);
            work.setThumbnailUrl(path);
        }

        // 2. Preview Video (Kiçik ölçülü) - Cloudinary-ə
        if (previewVideo != null && !previewVideo.isEmpty()) {
            if (work.getPreviewVideoUrl() != null) cloudinaryService.deleteFile(work.getPreviewVideoUrl());

            String path = cloudinaryService.uploadFile(previewVideo);
            work.setPreviewVideoUrl(path);
        }

        // 3. Thumbnail hələ də yoxdursa və video Cloudinary-dədirsə, videodan JPG hazırla
        if ((work.getThumbnailUrl() == null || work.getThumbnailUrl().isEmpty())
                && work.getVideoUrl() != null && work.getVideoUrl().contains("cloudinary")) {
            work.setThumbnailUrl(work.getVideoUrl().replace(".mp4", ".jpg").replace(".mov", ".jpg"));
        }
    }
}