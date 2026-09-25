package com.example.cinechord.Service;

import com.example.cinechord.Dto.response.PublicBackstageItemDto;
import com.example.cinechord.Dto.response.BackstageItemResponseDto;
import com.example.cinechord.Dto.request.BackstageItemRequestDto;
import com.example.cinechord.Dto.request.ReorderBackstageItemsRequestDto;
import com.example.cinechord.Dto.request.UploadUrlRequestDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface BackstageItemService {
    List<BackstageItemResponseDto> getAll();


    BackstageItemResponseDto findById(Long id);

    void reorder(@Valid ReorderBackstageItemsRequestDto request);

    void delete(Long id);

    BackstageItemResponseDto update(Long id, @Valid BackstageItemRequestDto request);

    BackstageItemResponseDto create(@Valid BackstageItemRequestDto request);

    UploadUrlResponseDto generateUploadUrl(UploadUrlRequestDto request);

    BackstageItemResponseDto updatePublished(Long id, @NotNull(message = "Published status is required") boolean published);

    List<BackstageItemResponseDto> getAllBackstageItems();

    List<PublicBackstageItemDto> getPublished();

}
