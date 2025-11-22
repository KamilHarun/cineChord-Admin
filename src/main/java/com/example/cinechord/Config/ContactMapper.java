package com.example.cinechord.Config;

import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContactMapper {

    Contact toEntity(ContactRequestDto requestDto);
    // 2. Response
    ContactResponseDto toDto(Contact contact);

}
