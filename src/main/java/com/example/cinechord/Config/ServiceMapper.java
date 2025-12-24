package com.example.cinechord.Config;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Entity.Service;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceMapper {

    Service toEntity(ServiceRequestDto dto);

    ServiceResponseDto toDto(Service entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ServiceRequestDto dto, @MappingTarget Service entity);

    @Mapping(source = "title", target = "title")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "bulletPoints", target = "bulletPoints")
    @Mapping(source = "processSteps", target = "processSteps")
    ServiceResponseDto toEnDto(Service service);

    // AZ
    @Mapping(source = "titleAz", target = "title")
    @Mapping(source = "descriptionAz", target = "description")
    @Mapping(source = "bulletPointsAz", target = "bulletPoints")
    @Mapping(source = "processStepsAz", target = "processSteps")
    ServiceResponseDto toAzDto(Service service);
}
