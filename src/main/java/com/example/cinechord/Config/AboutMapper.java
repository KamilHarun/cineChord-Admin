package com.example.cinechord.Config;

import com.example.cinechord.Dto.AboutRequestDto;
import com.example.cinechord.Dto.AboutResponseDto;
import com.example.cinechord.Entity.About;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AboutMapper {

    AboutResponseDto toAboutResponseDto(About about);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "videoUrl", ignore = true)  // ⬅️ ƏN VACIB: videoUrl mapper tərəfindən dəyişdirilməsin!
    void updateEntityFromDto(AboutRequestDto dto, @MappingTarget About about);
}

