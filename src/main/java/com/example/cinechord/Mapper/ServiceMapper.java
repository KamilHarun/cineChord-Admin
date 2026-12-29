package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import org.mapstruct.*;

import java.util.List;


@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        builder = @org.mapstruct.Builder(disableBuilder = true)
)
public interface ServiceMapper {

    // Yeni xidmət: id və audit sahələri formadan gəlməməlidir (client id göndərib başqa sətri əzə bilməsin)
    @Mapping(target = "id", ignore = true)
    Service toEntity(ServiceRequestDto dto);

    // Admin paneli üçün: bütün sahələr (AZ + EN) olduğu kimi
    ServiceResponseDto toDto(Service entity);

    // null gələn sahə mövcud dəyəri pozmur (formada göndərilməyən sahələr qorunur)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromRequest(ServiceRequestDto dto, @MappingTarget Service entity);

    // EN (public): əlavə @Mapping lazım deyil, adlar eynidir
    ServiceResponseDto toEnDto(Service service);

    // AZ (public): AZ sahə boşdursa, EN sahəni fallback kimi qaytarır
    @Mapping(target = "title",
            expression = "java(firstNonBlank(service.getTitleAz(), service.getTitle()))")
    @Mapping(target = "description",
            expression = "java(firstNonBlank(service.getDescriptionAz(), service.getDescription()))")
    @Mapping(target = "bulletPoints",
            expression = "java(firstNonEmpty(service.getBulletPointsAz(), service.getBulletPoints()))")
    @Mapping(target = "processSteps",
            expression = "java(firstNonEmpty(service.getProcessStepsAz(), service.getProcessSteps()))")
    ServiceResponseDto toAzDto(Service service);

    default String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary;
        }
        return fallback;
    }

    default List<String> firstNonEmpty(List<String> primary, List<String> fallback) {
        if (primary != null && !primary.isEmpty()) {
            return primary;
        }
        return fallback;
    }
}