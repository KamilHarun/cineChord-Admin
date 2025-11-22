package com.example.cinechord.Config;

import com.example.cinechord.Dto.ServiceRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceMapper {

    // 1. DTO -> Entity (ServiceMapper.java:19 XƏTASI FIX OLDU)

    Service toEntity(ServiceRequestDto requestDto);

    void updateEntityFromRequest(ServiceRequestDto request, @MappingTarget Service service);

    // 3. Response
    ServiceResponseDto toDto(Service service);
}
