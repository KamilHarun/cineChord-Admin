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


    // Response DTO - İngilis (default)
    AboutResponseDto toAboutResponseDto(About about);

    // Response DTO - Azərbaycan
    @Mapping(source = "mainTitleAz", target = "mainTitle")
    @Mapping(source = "subTitleAz", target = "subTitle")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachText")
    @Mapping(source = "addressAz", target = "address")
    AboutResponseDto toAboutResponseDtoAz(About about);

    // ✅ DÜZƏLİŞ: HƏM İNGİLİS, HƏM AZƏRBAYCAN field-lərini map et
    @Mapping(source = "mainTitle", target = "mainTitle")
    @Mapping(source = "mainTitleAz", target = "mainTitleAz")
    @Mapping(source = "subTitle", target = "subTitle")
    @Mapping(source = "subTitleAz", target = "subTitleAz")
    @Mapping(source = "whoWeAreText", target = "whoWeAreText")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreTextAz")
    @Mapping(source = "ourMissionText", target = "ourMissionText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionTextAz")
    @Mapping(source = "ourApproachText", target = "ourApproachText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachTextAz")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "addressAz", target = "addressAz")
    @Mapping(source = "phone" , target = "phone")
    @Mapping(source = "email" , target = "email")
    void updateEntityFromDto(AboutRequestDto dto, @MappingTarget About about);
}
