package com.example.cinechord.Config;

import com.example.cinechord.Dto.WorkRequestDto;
import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.*;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    Work toEntity(WorkRequestDto requestDto);

    // 2. Entity -> Response DTO (Oxumaq üçün)
    WorkResponseDto toDto(Work work);

    // 3. UPDATE zamanı - NullValuePropertyMappingStrategy.SET_TO_NULL
    // Bu sayəsində, forma boş göndərilsə, NULL dəyər saxlanılacaq
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "showInGallery", ignore = true)

    // ✅ SET_TO_NULL = NULL olursa, db-yə NULL yazır
    @Mapping(target = "location", source = "request.location",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)

    @Mapping(target = "agency", source = "request.agency",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)

    @Mapping(target = "productionYear", source = "request.productionYear",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)

    @Mapping(target = "slug", source = "request.slug",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)

    @Mapping(target = "description", source = "request.description",
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)

    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}
















