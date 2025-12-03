package com.example.cinechord.Config;

import com.example.cinechord.Dto.WorkRequestDto;
import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    // 1. DTO -> Entity (Yaratmaq üçün) - WorkMapper.java:20 XƏTASI FIX OLDU

    Work toEntity(WorkRequestDto requestDto);

    // 2. Entity -> Response DTO (Oxumaq üçün)
    WorkResponseDto toDto(Work work);

    // 3. Update (Mövcud olanı yeniləmək) - WorkMapper.java:31 XƏTASI FIX OLDU
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "showInGallery", ignore = true)
    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}
