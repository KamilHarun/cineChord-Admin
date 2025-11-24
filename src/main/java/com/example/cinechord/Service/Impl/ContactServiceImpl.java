package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ContactMapper;
import com.example.cinechord.Config.WorkMapper;
import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import com.example.cinechord.Exception.BadRequestException;
import com.example.cinechord.Repository.ContactRepository;
import com.example.cinechord.Service.ContactService;
import com.example.cinechord.Service.MailService;
import com.example.cinechord.Service.WorkService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final MailService mailService;

    @Value("${spring.mail.username}")
    private String recipientEmail;

    @Override
    @Transactional
    public String sendMessage(ContactRequestDto contactRequestDto) {

        // 2. Subject və Content hazırla
        String subject = buildSubject(contactRequestDto);
        String content = buildContent(contactRequestDto);

        // 3. Əvvəlcə email göndər (əgər uğursuz olarsa, bazaya yazılmasın)
        try {
            mailService.sendSimpleMail(recipientEmail, subject, content);
            log.info("Contact email sent successfully from: {}", contactRequestDto.getEmail());
        } catch (Exception e) {
            log.error("Failed to send contact email from: {}", contactRequestDto.getEmail());
            throw e; // Exception GlobalHandler-ə gedəcək, transaction rollback olacaq
        }

        // 4. Email uğurlu göndərildisə, indi bazaya yaz
        Contact contact = contactMapper.toEntity(contactRequestDto);
        contactRepository.save(contact);
        log.info("Contact saved to database from: {}", contactRequestDto.getEmail());

        return "Mesajınız uğurla göndərildi";
    }

    private String buildSubject(ContactRequestDto dto) {
        return "Yeni Əlaqə Mesajı: " + (
                dto.getSubject() != null && !dto.getSubject().isEmpty() ?
                        dto.getSubject() : "Mövzu qeyd edilməyib"
        );
    }

    private String buildContent(ContactRequestDto dto) {
        return String.format(
                """
                ═══════════════════════════════════
                📧 YENİ ƏLAQƏ MESAJI
                ═══════════════════════════════════
                
                👤 Ad: %s
                📨 Email: %s
                
                💬 Mesaj:
                %s
                
                📰 Newsletter Abunəliyi: %s
                
                ═══════════════════════════════════
                """,
                dto.getName(),
                dto.getEmail(),
                dto.getMessage(),
                dto.isNewsletter() ? "✓ Bəli" : "✗ Xeyr"
        );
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