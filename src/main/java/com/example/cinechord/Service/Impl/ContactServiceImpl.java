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

    @Value("${brevo.recipient.email}")
    private String recipientEmail;

    @Override
    @Transactional
    public String sendMessage(ContactRequestDto contactRequestDto) {

        // 1) DB-ə yaz
        Contact contact = contactMapper.toEntity(contactRequestDto);
        contactRepository.save(contact);
        log.info("Contact saved from: {}", contactRequestDto.getEmail());

        // 2) Mail-i async göndər
        String subject = buildSubject(contactRequestDto);
        String content = buildContent(contactRequestDto);

        CompletableFuture.runAsync(() -> {
            try {
                mailService.sendSimpleMail(recipientEmail, subject, content);
                log.info("Email sent to {} from {}", recipientEmail, contactRequestDto.getEmail());
            } catch (Exception e) {
                log.error("Email sending failed from {}", contactRequestDto.getEmail(), e);
            }
        });

        return "Mesajınız uğurla göndərildi";
    }

    private String buildSubject(ContactRequestDto dto) {
        return "🎬 Yeni Əlaqə Mesajı: " + (
                dto.getSubject() != null && !dto.getSubject().isEmpty()
                        ? dto.getSubject()
                        : "Mövzu yoxdur"
        );
    }

    private String buildContent(ContactRequestDto dto) {
        return String.format("""
                ═══════════════════════════════
                🎬 CINECHORD CONTACT FORM
                ═══════════════════════════════

                👤 Ad: %s
                📧 Email: %s

                💬 Mesaj:
                %s

                📰 Newsletter: %s
                ═══════════════════════════════
                """,
                dto.getName(),
                dto.getEmail(),
                dto.getMessage(),
                dto.isNewsletter() ? "✓ Bəli" : "✗ Xeyr"
        );
    }

    @Override
    public List<ContactResponseDto> getAllMessages() {
        return contactRepository.findAllByOrderByCreatedAtDesc().stream()  // Sıralama əlavə edin
                .map(contactMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactResponseDto> getUnreadMessages() {
        return contactRepository.findByIsReadFalseOrderByCreatedAtDesc().stream()  // Yalnız oxunmamışlar
                .map(contactMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        contact.setRead(true);
        contactRepository.save(contact);
    }

    @Override
    @Transactional
    public void deleteMessage(Long id) {
        if (!contactRepository.existsById(id)) {
            throw new BadRequestException("Contact not found");
        }
        contactRepository.deleteById(id);
    }
}