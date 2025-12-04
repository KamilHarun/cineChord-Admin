package com.example.cinechord.Config;

import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WorkMapper {

    Work toEntity(WorkRequestDto requestDto);
    WorkResponseDto toDto(Work work);

//    @Mapping(target = "agency", source = "request.agency",
//            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
//    @Mapping(target = "location", source = "request.location",
//            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
//    @Mapping(target = "productionYear", source = "request.productionYear",
//            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    void updateEntityFromRequest(WorkRequestDto request, @MappingTarget Work work);
}














