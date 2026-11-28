package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.HomeSlideRequestDto;
import com.example.cinechord.Dto.response.HomeSlideResponseDto;
import com.example.cinechord.Dto.response.PublicHomeSlideDto;
import com.example.cinechord.Entity.HomeSlide;
import org.mapstruct.*;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface HomeSlideMapper {

    HomeSlide toEntity(HomeSlideRequestDto requestDto);

    HomeSlideResponseDto toDto(HomeSlide homeSlide);

    PublicHomeSlideDto toPublicDto(HomeSlide homeSlide);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(HomeSlideRequestDto requestDto, @MappingTarget HomeSlide entity);


}
