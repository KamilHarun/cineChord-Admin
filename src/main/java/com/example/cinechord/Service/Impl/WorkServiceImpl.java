package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.RestPage;
import com.example.cinechord.Enum.VideoStatus;
import com.example.cinechord.Enum.WorkGroup;
import com.example.cinechord.Mapper.WorkMapper;
import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import com.example.cinechord.Exception.WorkNotFoundException;
import com.example.cinechord.Repository.WorkRepository;
import com.example.cinechord.Service.CloudinaryService;
import com.example.cinechord.Service.R2Service;
import com.example.cinechord.Service.VideoProducer;
import com.example.cinechord.Service.WorkService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.cinechord.Enum.ErrorMessage.WORK_NOT_FOUND_EXCEPTION;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkServiceImpl implements WorkService {
    private final WorkRepository workRepository;
    private final WorkMapper workMapper;
    private final CloudinaryService cloudinaryService;
    private final R2Service r2Service;
    private final VideoProducer videoProducer;

    // Qalereya həmişə eyni sabit sıra ilə qaytarılır: sortOrder, sonra id (səhifələr arasında iş atlanmasın/təkrarlanmasın)
    private static final Sort GALLERY_SORT = Sort.by(Sort.Direction.ASC, "sortOrder", "id");

    // ===================== PUBLIC (CACHE) =====================

    /**
     * Works səhifəsi: tab (ALL/FILMS/COMMERCIAL/CLIPS) serverdə filtrlənir, səhifələmə də filtrlənmiş siyahıya görədir.
     * Cache açarında yalnız tab, səhifə nömrəsi və ölçü var (müştərinin sort göndərməsi cache-i şişirməsin).
     */
    @Override
    @Cacheable(value = "works",
            key = "'gallery:' + (#group == null ? 'ALL' : #group.name()) + ':' + #pageable.pageNumber + ':' + #pageable.pageSize")
    public Page<WorkResponseDto> getGalleryWorks(WorkGroup group, Pageable pageable) {
        Pageable stable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), GALLERY_SORT);

        Page<Work> page = (group == null || group == WorkGroup.ALL)
                ? workRepository.findByActiveTrueAndShowInGalleryTrue(stable)
                : workRepository.findByActiveTrueAndShowInGalleryTrueAndCategoryIn(group.types(), stable);

        List<WorkResponseDto> content = page.getContent().stream()
                .map(workMapper::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
        return new RestPage<>(content, stable, page.getTotalElements());
    }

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
        return workRepository
                .findByActiveTrue(Sort.by(Sort.Direction.ASC, "sortOrder", "id"))
                .stream()
                .map(workMapper::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public Page<WorkResponseDto> getAllAdminWorks(Pageable pageable) {
        Pageable stable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "sortOrder", "id")
        );
        Page<Work> page = workRepository.findAllByActiveTrue(stable);
        List<WorkResponseDto> content = page.getContent().stream().map(workMapper::toDto).toList();
        return new PageImpl<>(content, stable, page.getTotalElements());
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
        work.setShowInGallery(request.getShowInGallery() == null || request.getShowInGallery());

        handleFiles(work, imageFile, previewVideoFile);

        // R2 videosudursa, keyfiyyət variantları üçün emal növbəsinə qoyulacaq
        boolean needsProcessing = isR2Video(work.getVideoUrl());
        work.setVideoRenditions(null);
        work.setVideoStatus(needsProcessing ? VideoStatus.PENDING : VideoStatus.NONE);

        Work saved = workRepository.save(work);

        if (needsProcessing) {
            sendAfterCommit(saved.getId());
        }

        return workMapper.toDto(saved);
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
        boolean wasActive = work.isActive();

        // Formadan boş video URL gələrsə mövcud video QORUNUR (təsadüfən silinməsin)
        String requestedVideoUrl = request.getVideoUrl();
        boolean videoUrlBlank = requestedVideoUrl == null || requestedVideoUrl.isBlank();

        if (wasActive && newOrder != null && newOrder > 0 && oldOrder != null && !oldOrder.equals(newOrder)) {
            if (newOrder > oldOrder) {
                workRepository.shiftUpBetween(oldOrder, newOrder);
            } else {
                workRepository.shiftDownBetween(newOrder, oldOrder);
            }
        }

        workMapper.updateEntityFromRequest(request, work);
        work.setVideoUrl(videoUrlBlank ? oldVideoUrl : requestedVideoUrl.trim());

        if (newOrder != null && newOrder > 0) {
            work.setSortOrder(newOrder);
        }

        // Aktiv iş bu yeniləmə ilə deaktiv oldusa, ondan sonrakıları yuxarı çək
        if (wasActive && !work.isActive() && work.getSortOrder() != null) {
            workRepository.shiftSortOrderUpAfterDelete(work.getSortOrder());
        }

        // Video yalnız dolu və FƏRQLİ link gələndə dəyişmiş sayılır
        boolean videoChanged = !videoUrlBlank && !work.getVideoUrl().equals(oldVideoUrl);

        // Köhnə video və bütün keyfiyyət variantları yalnız transaction UĞURLA bitəndən sonra silinir
        if (videoChanged && isR2Video(oldVideoUrl)) {
            runAfterCommit(() -> r2Service.deleteVideoAndRenditions(oldVideoUrl));
        }

        handleFiles(work, imageFile, previewVideoFile);

        boolean needsProcessing = false;
        if (videoChanged) {
            // Köhnə variantlar etibarsızdır: yeni video üçün yenidən emal lazımdır
            needsProcessing = isR2Video(work.getVideoUrl());
            work.setVideoRenditions(null);
            work.setVideoStatus(needsProcessing ? VideoStatus.PENDING : VideoStatus.NONE);
        }

        Work saved = workRepository.save(work);

        if (needsProcessing) {
            sendAfterCommit(saved.getId());
        }

        return workMapper.toDto(saved);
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

    // Yalnız bizim R2 public linki (təsadüfən "r2" sözü olan başqa link sayılmır)
    private boolean isR2Video(String url) {
        return r2Service.isR2Url(url);
    }

    // Kodu DB transaction commit olandan SONRA işlədir; xəta sorğunu pozmur
    private void runAfterCommit(Runnable task) {
        Runnable safe = () -> {
            try {
                task.run();
            } catch (Exception e) {
                log.error("Commit-dən sonrakı əməliyyat uğursuz oldu", e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    safe.run();
                }
            });
        } else {
            safe.run();
        }
    }

    // Mesaj yalnız DB transaction commit olandan SONRA göndərilir.
    // Əks halda consumer işi görəndə Work hələ bazada olmaya bilər.
    private void sendAfterCommit(Long workId) {
        runAfterCommit(() -> videoProducer.send(workId));
    }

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