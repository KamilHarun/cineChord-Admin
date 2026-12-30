package com.example.cinechord.Service.Impl;

import com.example.cinechord.Dto.request.HomeSlideRequestDto;
import com.example.cinechord.Dto.request.UploadUrlRequestDto;
import com.example.cinechord.Dto.response.HomeSlideResponseDto;
import com.example.cinechord.Dto.response.PublicHomeSlideDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import com.example.cinechord.Entity.HomeSlide;
import com.example.cinechord.Enum.UploadKind;
import com.example.cinechord.Exception.BadRequestException;
import com.example.cinechord.Enum.ErrorMessage;
import com.example.cinechord.Exception.HomeSlideNotFoundException;
import com.example.cinechord.Mapper.HomeSlideMapper;
import com.example.cinechord.Repository.HomeSlideRepository;
import com.example.cinechord.Service.HomeSlideService;
import com.example.cinechord.Service.R2Service;
import com.example.cinechord.Service.VideoProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional
public class HomeSlideServiceImpl implements HomeSlideService {


    @Value("${application.r2.public-url}")
    private String r2PublicUrl;

    private final HomeSlideRepository homeSlideRepository;
    private final R2Service r2Service;
    private final HomeSlideMapper homeSlideMapper;
    private final VideoProducer videoProducer;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public UploadUrlResponseDto uploadUrl(UploadUrlRequestDto request) {
        boolean isVideo = request.getKind() == UploadKind.VIDEO;
        String contentType = request.getContentType();

        if (contentType == null ||
                !contentType.toLowerCase(Locale.ROOT).startsWith(isVideo ? "video/" : "image/")) {
            throw new BadRequestException(ErrorMessage.INVALID_CONTENT_TYPE.format(contentType));
        }
        if (request.getFileName() == null || request.getFileName().isBlank()) {
            throw new BadRequestException(ErrorMessage.FILE_NAME_REQUIRED.getMessage());
        }

        String fileName = UUID.randomUUID() + "-"
                + request.getFileName().replaceAll("[^A-Za-z0-9._-]", "_");
        String key = (isVideo ? "home-slides/videos/" : "home-slides/posters/") + fileName;
        Map<String, String> result = r2Service.generateUploadUrl(key, contentType);

        return UploadUrlResponseDto.builder()
                .uploadUrl(result.get("uploadUrl"))
                .key(result.get("fileKey"))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeSlideResponseDto> getAll() {
        log.info("Home slides fetched");
        return homeSlideRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public HomeSlideResponseDto getById(Long id) {
        log.info("Home slide fetched");
        return toDto(findItemById(id));
    }

    @Override
    @CacheEvict(value = "home-public", allEntries = true)
    public HomeSlideResponseDto create(HomeSlideRequestDto request) {
        HomeSlide entity = homeSlideMapper.toEntity(request);

        if (entity.getSortOrder() == null) {
            entity.setSortOrder(
                    homeSlideRepository.findTopByOrderBySortOrderDesc()
                            .map(x -> x.getSortOrder() + 1)
                            .orElse(0));
        }

        HomeSlide saved = homeSlideRepository.save(entity);
        onVideoChanged(null, saved.getVideoKey());

        log.info("Home slide created");
        return toDto(saved);
    }

    @Override
    @CacheEvict(value = "home-public", allEntries = true)
    public HomeSlideResponseDto update(Long id, HomeSlideRequestDto request) {
        HomeSlide entity = findItemById(id);
        String oldKey = entity.getVideoKey();
        homeSlideMapper.updateEntity(request, entity);

        HomeSlide saved = homeSlideRepository.save(entity);
        onVideoChanged(oldKey, saved.getVideoKey());

        log.info("Home slide updated");
        return toDto(saved);
    }

    @Override
    @CacheEvict(value = "home-public", allEntries = true)
    public HomeSlideResponseDto updatePublished(Long id, boolean published) {
        HomeSlide homeSlide = findItemById(id);
        homeSlide.setPublished(published);

        log.info("Home slide publish status updated");
        return toDto(homeSlideRepository.save(homeSlide));
    }

    @Override
    @CacheEvict(value = "home-public", allEntries = true)
    public void reorder(List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            HomeSlide homeSlide = findItemById(ids.get(i));
            homeSlide.setSortOrder(i);
            homeSlideRepository.save(homeSlide);
        }
        log.info("Home slides reordered");
    }

    @Override
    @CacheEvict(value = "home-public", allEntries = true)
    public void delete(Long id) {
        HomeSlide slide = findItemById(id);
        String videoKey = slide.getVideoKey();
        homeSlideRepository.delete(slide);
        deleteRenditionsQuietly(videoKey);
        log.info("Home slide deleted");
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "home-public", key = "'all'")
    public List<PublicHomeSlideDto> getPublished() {
        return homeSlideRepository.findAllByPublishedTrueOrderBySortOrderAsc()
                .stream()
                .map(this::toPublicDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /* ---------- helpers ---------- */

    /** Video açarı dəyişibsə: köhnə variantları sil, yenisini emala göndər. */
    private void onVideoChanged(String oldKey, String newKey) {
        if (Objects.equals(oldKey, newKey)) return;
        deleteRenditionsQuietly(oldKey);
        if (newKey != null && !newKey.isBlank()) {
            videoProducer.sendVideoKey(newKey);
        }
    }

    private void deleteRenditionsQuietly(String key) {
        if (key == null || key.isBlank()) return;
        try {
            r2Service.deleteRenditions(key);
        } catch (Exception e) {
            log.warn("Video variantları silinmədi: key={}", key, e);
        }
    }

    private HomeSlide findItemById(Long id) {
        return homeSlideRepository.findById(id).orElseThrow(() ->
                new HomeSlideNotFoundException(
                        ErrorMessage.HOME_SLIDE_NOT_FOUND_EXCEPTION.format(id)));
    }

    private HomeSlideResponseDto toDto(HomeSlide s) {
        HomeSlideResponseDto dto = homeSlideMapper.toDto(s);
        dto.setPosterUrl(url(s.getPosterKey()));
        dto.setVideoUrl(url(s.getVideoKey()));
        return dto;
    }

    private PublicHomeSlideDto toPublicDto(HomeSlide s) {
        PublicHomeSlideDto dto = homeSlideMapper.toPublicDto(s);
        dto.setPosterUrl(url(s.getPosterKey()));
        dto.setVideoUrl(url(s.getVideoKey()));
        return dto;
    }

    private String url(String key) {
        return (key == null || key.isBlank()) ? "" : r2PublicUrl + "/" + key;
    }
}