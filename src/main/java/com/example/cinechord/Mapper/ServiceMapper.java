package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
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

    // AZ (public): AZ mətn boşdursa EN mətnə qayıdır, yoxsa saytda boş başlıq/boş siyahı görünürdü.
    // Admin formada AZ sahəsi boş buraxılanda DB-yə null yox, "" yazılır, ona görə yalnız null yoxlamaq kifayət etmir.
    @Mapping(target = "title", expression = "java(ServiceMapper.firstNonBlank(service.getTitleAz(), service.getTitle()))")
    @Mapping(target = "description", expression = "java(ServiceMapper.firstNonBlank(service.getDescriptionAz(), service.getDescription()))")
    @Mapping(target = "bulletPoints", expression = "java(ServiceMapper.firstNonEmpty(service.getBulletPointsAz(), service.getBulletPoints()))")
    @Mapping(target = "processSteps", expression = "java(ServiceMapper.firstNonEmpty(service.getProcessStepsAz(), service.getProcessSteps()))")
    ServiceResponseDto toAzDto(Service service);

    // static interface metodları MapStruct tərəfindən mapping metodu sayılmır, yalnız ifadədə çağırılır
    static String firstNonBlank(String primary, String fallback) {
        return (primary != null && !primary.isBlank()) ? primary : fallback;
    }

    static java.util.List<String> firstNonEmpty(java.util.List<String> primary, java.util.List<String> fallback) {
        return (primary != null && !primary.isEmpty()) ? primary : fallback;
    }
}