package com.example.cinechord.Config;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Entity.About;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AboutMapper {

    // Mövcud (EN default)
    AboutResponseDto toAboutResponseDto(About about);

    // AZ mapping
    @Mapping(source = "mainTitleAz", target = "mainTitle")
    @Mapping(source = "subTitleAz", target = "subTitle")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachText")
    @Mapping(source = "addressAz", target = "address")
    void updateEntityFromDto(AboutRequestDto dto, @MappingTarget About about);

    // AZ mapping
    @Mapping(source = "mainTitleAz", target = "mainTitle")
    @Mapping(source = "subTitleAz", target = "subTitle")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachText")
    @Mapping(source = "addressAz", target = "address")
    AboutResponseDto toAboutResponseDtoAz(About about);
}
