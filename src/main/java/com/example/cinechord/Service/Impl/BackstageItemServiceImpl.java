package com.example.cinechord.Service.Impl;

import com.example.cinechord.Enum.UploadKind;
import com.example.cinechord.Mapper.BackstageItemMapper;
import com.example.cinechord.Dto.request.BackstageItemRequestDto;
import com.example.cinechord.Dto.response.PublicBackstageItemDto;
import com.example.cinechord.Dto.request.ReorderBackstageItemsRequestDto;
import com.example.cinechord.Dto.request.UploadUrlRequestDto;
import com.example.cinechord.Dto.response.BackstageItemResponseDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import com.example.cinechord.Entity.BackstageItem;
import com.example.cinechord.Repository.BackstageItemRepository;
import com.example.cinechord.Service.BackstageItemService;
import com.example.cinechord.Service.R2Service;
import com.example.cinechord.Service.VideoProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackstageItemServiceImpl implements BackstageItemService {

    // Admin paneldəki qaydalarla eynidir (BS_VIDEO_TYPES / BS_POSTER_TYPES)
    private static final Set<String> VIDEO_TYPES = Set.of("video/mp4");
    private static final Set<String> POSTER_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    @Value("${application.r2.public-url}")
    private String r2PublicUrl;

    private final BackstageItemRepository backstageItemRepository;
    private final R2Service r2Service;
    private final BackstageItemMapper backstageItemMapper;
    private final VideoProducer videoProducer;

    @Override
    @Transactional(readOnly = true)
    public List<BackstageItemResponseDto> getAll() {
        return backstageItemRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .map(backstageItemMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BackstageItemResponseDto findById(Long id) {
        return backstageItemMapper.toResponseDto(findItemById(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = "backstage-public", allEntries = true)
    public void reorder(ReorderBackstageItemsRequestDto request) {
        log.info("Reordering backstage items");

        List<Long> ids = request.getIds();
        for (int i = 0; i < ids.size(); i++) {
            findItemById(ids.get(i)).setSortOrder(i);
        }
    }

    // NOT: delete/update/create @Transactional deyil. Video emalı mesajı repository.save() commit
    // olandan SONRA göndərilməlidir; metod transaction daxilində olsa mesaj commit-dən əvvəl çıxardı.

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public void delete(Long id) {
        BackstageItem item = findItemById(id);
        String videoKey = item.getVideoKey();
        backstageItemRepository.deleteById(id);
        deleteRenditionsQuietly(videoKey);
        log.info("Backstage item deleted: {}", id);
    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public BackstageItemResponseDto update(Long id, BackstageItemRequestDto request) {
        BackstageItem item = findItemById(id);
        String oldKey = item.getVideoKey();
        backstageItemMapper.updateEntity(request, item);
        BackstageItem saved = backstageItemRepository.save(item);
        onVideoChanged(oldKey, saved.getVideoKey());
        log.info("Backstage item updated: {}", id);
        return backstageItemMapper.toResponseDto(saved);
    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public BackstageItemResponseDto create(BackstageItemRequestDto request) {
        BackstageItem saved = backstageItemRepository.save(backstageItemMapper.toEntity(request));
        log.info("Backstage item created: {}", saved.getId());
        onVideoChanged(null, saved.getVideoKey());
        return backstageItemMapper.toResponseDto(saved);
    }

    @Override
    public UploadUrlResponseDto generateUploadUrl(UploadUrlRequestDto request) {

        UploadKind kind = request.getKind();
        if (kind == null) {
            throw new IllegalArgumentException("Upload kind is required");
        }

        // Fayl tipi serverdə də yoxlanır (əvvəl yalnız admin panelin JS-i yoxlayırdı)
        String contentType = request.getContentType() == null
                ? "" : request.getContentType().toLowerCase(Locale.ROOT);
        Set<String> allowed = kind == UploadKind.VIDEO ? VIDEO_TYPES : POSTER_TYPES;
        if (!allowed.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported content type: " + request.getContentType());
        }

        String folder = kind == UploadKind.VIDEO ? "backstage/videos/" : "backstage/posters/";

        // Hər yükləmə unikal açar alır. Əks halda eyni adlı fayl (məs. avtomatik poster həmişə "poster.jpg")
        // əvvəlki yükləməni R2-də əzə bilərdi.
        String key = folder + UUID.randomUUID() + "_" + safeFileName(request.getFileName());

        log.info("Generating R2 upload URL: {}", key);

        Map<String, String> result = r2Service.generateUploadUrl(key, request.getContentType());

        return UploadUrlResponseDto.builder()
                .uploadUrl(result.get("uploadUrl"))
                .key(result.get("fileKey"))
                .build();
    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public BackstageItemResponseDto updatePublished(Long id, boolean published) {
        BackstageItem item = findItemById(id);
        item.setPublished(published);
        return backstageItemMapper.toResponseDto(backstageItemRepository.save(item));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "backstage-public", key = "'all'")
    public List<PublicBackstageItemDto> getPublished() {
        // sonundakı "/" olsa ünvanda "//" yaranmasın
        String base = r2PublicUrl.endsWith("/") ? r2PublicUrl.substring(0, r2PublicUrl.length() - 1) : r2PublicUrl;

        return backstageItemRepository.getAllPublishedItems()
                .stream()
                .map(item -> PublicBackstageItemDto.builder()
                        .title(item.getTitle())
                        .brand(item.getBrand())
                        .sortOrder(item.getSortOrder())
                        .videoUrl(base + "/" + item.getVideoKey())
                        .posterUrl(base + "/" + item.getPosterKey())
                        .build())
                .toList();
    }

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

    private BackstageItem findItemById(Long id) {
        return backstageItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Backstage item not found: " + id));
    }

    /** Yol hissəsini atır, yalnız [A-Za-z0-9._-] saxlayır, uzunluğu məhdudlaşdırır (açar ≤ 500 simvol). */
    private static String safeFileName(String name) {
        String n = name == null ? "" : name;
        int slash = Math.max(n.lastIndexOf('/'), n.lastIndexOf('\\'));
        n = n.substring(slash + 1).replaceAll("[^A-Za-z0-9._-]+", "_");
        if (n.isBlank() || n.chars().allMatch(c -> c == '.')) n = "file";
        if (n.length() > 120) n = n.substring(n.length() - 120);   // uzantı qalsın deyə sondan kəsilir
        return n;
    }
}