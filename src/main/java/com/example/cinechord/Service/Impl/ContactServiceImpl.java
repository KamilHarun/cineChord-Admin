package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ContactMapper;
import com.example.cinechord.Config.WorkMapper;
import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import com.example.cinechord.Repository.ContactRepository;
import com.example.cinechord.Service.ContactService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContactServiceImpl implements ContactService {
    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;
    private final WorkMapper workMapper;


    @Override
    public String sendMessage(ContactRequestDto contactRequestDto) {
        Contact contact = contactMapper.toEntity(contactRequestDto);
        contactRepository.save(contact);
        return "Your message sent successfully";

    }

    @Override
    public List<ContactResponseDto> getAllMessages() {
       return contactRepository.findAll().stream()
                .map(contactMapper::toDto).toList();
    }

    @Override
    public List<ContactResponseDto> getUnreadMessages() {
       return contactRepository.findAll().stream()
                .map(contactMapper::toDto).toList();
    }


    @Override
    public void markAsRead(Long id) {
        Contact contact = contactRepository.findById(id).orElseThrow(()->
                new RuntimeException("Contact not found"));
        contact.setIsRead(true);
        contactRepository.save(contact);
    }

    @Override
    public void deleteMessage(Long id) {
        contactRepository.deleteById(id);

    }
}