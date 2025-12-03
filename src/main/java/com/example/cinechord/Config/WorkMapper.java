package com.example.cinechord.Config;

import com.example.cinechord.Dto.WorkRequestDto;
import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.*;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    // 1. DTO -> Entity (Yaratmaq üçün) - WorkMapper.java:20 XƏTASI FIX OLDU

    Work toEntity(WorkRequestDto requestDto);

    // 2. Entity -> Response DTO (Oxumaq üçün)
    WorkResponseDto toDto(Work work);

    @Mapping(target = "active", ignore = true)
    @Mapping(target = "showInGallery", ignore = true)
    @Mapping(target = "location", source = "request.location", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agency", source = "request.agency", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "productionYear", source = "request.productionYear", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)

    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}

