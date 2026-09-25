package com.example.cinechord.Config;

import com.example.cinechord.Dto.response.PublicBackstageItemDto;
import com.example.cinechord.Dto.response.BackstageItemResponseDto;
import com.example.cinechord.Dto.request.BackstageItemRequestDto;
import com.example.cinechord.Entity.BackstageItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface BackstageItemMapper {

    BackstageItem toEntity(BackstageItemRequestDto requestDto);

    void updateEntity(
            BackstageItemRequestDto requestDto,
            @MappingTarget BackstageItem entity
    );

    BackstageItemResponseDto toResponseDto(BackstageItem entity);



}