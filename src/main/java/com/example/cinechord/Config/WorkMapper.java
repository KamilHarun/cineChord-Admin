package com.example.cinechord.Config;

import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    @Mapping(source = "featured", target = "featured")
    @Mapping(source = "active", target = "active")
    Work toEntity(WorkRequestDto requestDto);

    WorkResponseDto toDto(Work work);



    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "thumbnailUrl", ignore = true)
    @Mapping(target = "previewVideoUrl", ignore = true)
    @Mapping(target = "sortOrder", ignore = true)
    @Mapping(target = "showInGallery", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "slug", ignore = true)
    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}













