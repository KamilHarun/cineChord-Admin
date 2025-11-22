package com.example.cinechord.Service;

import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ContactService {

    String sendMessage(ContactRequestDto contactRequestDto);

    List<ContactResponseDto> getAllMessages();

    List<ContactResponseDto> getUnreadMessages();

    void markAsRead(Long id);

    void deleteMessage(Long id);
}
