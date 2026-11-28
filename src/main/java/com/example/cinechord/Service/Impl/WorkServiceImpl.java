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
        // Əgər request-də sortOrder verilibsə (məs: 5), həmin sıradan başla; verilməyibsə 1-ci sıraya qoy
        int targetOrder = (request.getSortOrder() != null && request.getSortOrder() > 0)
                ? request.getSortOrder()
                : 1;

        // Hədəf sıradan və ondan böyük olanların sırasını 1 addım aşağı sürüşdür
        workRepository.shiftSortOrderDown(targetOrder);

        Work work = workMapper.toEntity(request);
        work.setSortOrder(targetOrder);
        work.setActive(true);
        work.setShowInGallery(true);

        handleFiles(work, imageFile, previewVideoFile);

        return workMapper.toDto(workRepository.save(work));
    }

    @Override
    @Transactional
    @CacheEvict(value = "works", allEntries = true)
    public WorkResponseDto updateWork(Long id, WorkRequestDto request,
                                      MultipartFile imageFile, MultipartFile previewVideoFile) {
        Work work = workRepository.findById(id)
                .orElseThrow(() -> new WorkNotFoundException(WORK_NOT_FOUND_EXCEPTION));

        String oldVideoUrl = work.getVideoUrl();
        Integer oldOrder = work.getSortOrder();
        Integer newOrder = request.getSortOrder();

        // Sıra dəyişibsə, aralıqdakı elementləri sürüşdür
        if (newOrder != null && newOrder > 0 && oldOrder != null && !oldOrder.equals(newOrder)) {
            if (newOrder > oldOrder) {
                // Məsələn 2-dən 5-ə düşür -> 3, 4, 5-dəkilər 1 vahid yuxarı (-1) qalxır
                workRepository.shiftUpBetween(oldOrder, newOrder);
            } else {
                // Məsələn 5-dən 2-yə qalxır -> 2, 3, 4-dəkilər 1 vahid aşağı (+1) düşür
                workRepository.shiftDownBetween(newOrder, oldOrder);
            }
        }

        // 1. Sahələri yenilə
        workMapper.updateEntityFromRequest(request, work);

        // Yeni sortOrder göndərilibsə, hədəf sıranı dəqiq təyin et
        if (newOrder != null && newOrder > 0) {
            work.setSortOrder(newOrder);
        }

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

        Integer deletedOrder = work.getSortOrder();
        boolean wasActive = work.isActive();


        work.setActive(false);
        Work saved = workRepository.save(work);

        // Aktiv iş deaktiv edilirsə, ondan sonrakıların sırasını 1 vahid yuxarı çək
        if (wasActive && deletedOrder != null) {
            workRepository.shiftSortOrderUpAfterDelete(deletedOrder);
        }

        return workMapper.toDto(saved);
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