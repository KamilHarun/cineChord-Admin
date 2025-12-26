package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Dto.response.ContactResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ContactService {

    String sendMessage(ContactRequestDto contactRequestDto);

    List<ContactResponseDto> getAllMessages();

    List<ContactResponseDto> getUnreadMessages();

    void markAsRead(Long id);

    void deleteMessage(Long id);

    List<ContactResponseDto> getContactInfos();


}
