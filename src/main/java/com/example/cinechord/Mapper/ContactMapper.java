package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Dto.response.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContactMapper {

    Contact toEntity(ContactRequestDto requestDto);
    // 2. Response
    ContactResponseDto toDto(Contact contact);

}
