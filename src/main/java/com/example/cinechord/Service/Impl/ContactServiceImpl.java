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
import java.util.concurrent.CompletableFuture;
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

        // 1. Əvvəlcə database-ə yaz (tez)
        Contact contact = contactMapper.toEntity(contactRequestDto);
        contactRepository.save(contact);
        log.info("Contact saved to database from: {}", contactRequestDto.getEmail());

        // 2. Email-i async göndər (background-da)
        String subject = buildSubject(contactRequestDto);
        String content = buildContent(contactRequestDto);

        CompletableFuture.runAsync(() -> {
            try {
                mailService.sendSimpleMail(recipientEmail, subject, content);
                log.info("✅ Contact email sent successfully from: {}", contactRequestDto.getEmail());
            } catch (Exception e) {
                log.error("❌ Failed to send contact email from: {}", contactRequestDto.getEmail(), e);
                // Email xətası DB-yə təsir etməsin
            }
        });

        return "Mesajınız uğurla göndərildi";
    }

    private String buildSubject(ContactRequestDto dto) {
        String subject = dto.getSubject();
        return "🎬 Yeni Əlaqə Mesajı: " + (
                subject != null && !subject.isEmpty() ?
                        subject : "Mövzu qeyd edilməyib"
        );
    }

    private String buildContent(ContactRequestDto dto) {
        return String.format(
                "═══════════════════════════════\n" +
                        "🎬 CINECHORD CONTACT FORM\n" +
                        "═══════════════════════════════\n\n" +
                        "👤 Ad: %s\n" +
                        "📧 Email: %s\n\n" +
                        "💬 Mesaj:\n%s\n\n" +
                        "📰 Newsletter: %s\n" +
                        "═══════════════════════════════",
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
        contact.setRead(true);
        contactRepository.save(contact);
    }

    @Override
    public void deleteMessage(Long id) {
        contactRepository.deleteById(id);

    }
}