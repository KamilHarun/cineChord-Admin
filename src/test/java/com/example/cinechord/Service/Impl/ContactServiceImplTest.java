package com.example.cinechord.Service.Impl;

import com.example.cinechord.Mapper.ContactMapper;
import com.example.cinechord.Mapper.WorkMapper;
import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Repository.ContactRepository;
import com.example.cinechord.Service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ContactServiceImplTest {

    @Mock
    private  ContactRepository contactRepository;
    @Mock
    private  ContactMapper contactMapper;
    @Mock
    private  WorkMapper workMapper;
    @Mock
    private  MailService mailService;

    @InjectMocks
    private ContactServiceImpl contactService;

    @BeforeEach
    void setUp() {
        // Private sahəyə dəyər mənimsətmək üçün Reflection istifadə edirik
        ReflectionTestUtils.setField(contactService, "recipientEmail", "admin@cinechord.az");
    }

    @Test
    @DisplayName("Send message - Successful")
    void sendMessage() {
        ContactRequestDto contactRequestDto = new ContactRequestDto();
        contactRequestDto.setEmail("admin@cinechord.az");
        contactRequestDto.setMessage("Hello CineChord");
        contactRequestDto.setId(1L);
        contactRequestDto.setName("CineChord");
        contactRequestDto.setMessage("Salam");
        contactRequestDto.setSenderMail("cine@cinechord.az");



    }

    @Test
    void getAllMessages() {
    }

    @Test
    void getUnreadMessages() {
    }

    @Test
    void markAsRead() {
    }

    @Test
    void deleteMessage() {
    }
}