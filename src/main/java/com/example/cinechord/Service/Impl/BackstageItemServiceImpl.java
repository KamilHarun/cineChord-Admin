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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackstageItemServiceImpl implements BackstageItemService {

    @Value("${application.r2.public-url}")
    private String r2PublicUrl;

    private final BackstageItemRepository backstageItemRepository;
    private final R2Service r2Service;
    private final BackstageItemMapper backstageItemMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BackstageItemResponseDto> getAll() {

        log.info("Backstage items fetched");
       return backstageItemRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .map(backstageItemMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BackstageItemResponseDto findById(Long id) {
        log.info("Backstage item fetched");
        BackstageItem byId = backstageItemRepository.findById(id).orElseThrow(()->

                new RuntimeException("Backstage Item not found"));

       return backstageItemMapper.toResponseDto(byId);

    }

    @Override
    public void reorder(ReorderBackstageItemsRequestDto request) {

        log.info("Reordering backstage items");

        List<Long> ids = request.getIds();

        for (int i = 0; i < ids.size(); i++) {

            BackstageItem item = findItemById(ids.get(i));

            item.setSortOrder(i);
        }
    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public void delete(Long id) {
        log.info("Backstage item deleted");
        BackstageItem byId = backstageItemRepository.findById(id).orElseThrow(()->
                new RuntimeException("Backstage Item not found"));
        backstageItemRepository.deleteById(id);

    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public BackstageItemResponseDto update(Long id, BackstageItemRequestDto request) {
        log.info("Backstage item updated");
        BackstageItem byId = backstageItemRepository.findById(id).orElseThrow(()->
                new RuntimeException("Backstage Item not found"));
        backstageItemMapper.updateEntity(request, byId);
        return backstageItemMapper.toResponseDto(backstageItemRepository.save(byId));
    }

    @Override
    @CacheEvict(value = "backstage-public", allEntries = true)
    public BackstageItemResponseDto create(BackstageItemRequestDto request) {
        log.info("Backstage item created");
        BackstageItem entity = backstageItemMapper.toEntity(request);
        backstageItemRepository.save(entity);
        log.info("Backstage item saved");
        return backstageItemMapper.toResponseDto(entity);
    }

    @Override
    public UploadUrlResponseDto generateUploadUrl(UploadUrlRequestDto request) {

        log.info("Generating R2 upload URL for file: {}", request.getFileName());

        String folder = request.getKind() == UploadKind.VIDEO
                ? "backstage/videos/"
                : "backstage/posters/";

        String prefixedFileName = folder + request.getFileName();

        Map<String, String> result = r2Service.generateUploadUrl(
                prefixedFileName,
                request.getContentType()
        );

        return UploadUrlResponseDto.builder()
                .uploadUrl(result.get("uploadUrl"))
                .key(result.get("fileKey"))
                .build();
    }

    @Override
    public BackstageItemResponseDto updatePublished(
            Long id,
            boolean published
    ) {

        log.info(
                "Updating published status for backstage item: {}",
                id
        );

        BackstageItem item = findItemById(id);

        item.setPublished(published);

        return backstageItemMapper.toResponseDto(
                backstageItemRepository.save(item)
        );
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "backstage-public", key = "'all'")
    public List<PublicBackstageItemDto> getPublished() {
        return backstageItemRepository.getAllPublishedItems()
                .stream()
                .map(item -> PublicBackstageItemDto.builder()
                        .title(item.getTitle())
                        .brand(item.getBrand())
                        .sortOrder(item.getSortOrder())
                        .videoUrl(r2PublicUrl + "/" + item.getVideoKey())
                        .posterUrl(r2PublicUrl + "/" + item.getPosterKey())
                        .build())
                .toList();
    }

    private BackstageItem findItemById(Long id) {
        return backstageItemRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Backstage item not found: " + id
                        )
                );
    }
}
