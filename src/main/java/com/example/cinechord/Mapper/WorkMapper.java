package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    Work toEntity(WorkRequestDto requestDto);

    WorkResponseDto toDto(Work work);

    // null gələn sahələr (məs. showInGallery) mövcud dəyəri pozmur
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "slug", ignore = true) // Slug kodla generate olunur, request-dən gəlmir
    @Mapping(target = "videoStatus", ignore = true)
    @Mapping(target = "videoRenditions", ignore = true)
    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}