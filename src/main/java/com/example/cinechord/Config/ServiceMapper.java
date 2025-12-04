package com.example.cinechord.Config;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceMapper {

    Service toEntity(ServiceRequestDto dto);

    ServiceResponseDto toDto(Service entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ServiceRequestDto dto, @MappingTarget Service entity);
}
