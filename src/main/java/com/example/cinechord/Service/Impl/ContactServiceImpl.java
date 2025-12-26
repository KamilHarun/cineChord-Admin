package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ContactMapper;
import com.example.cinechord.Config.WorkMapper;
import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Dto.response.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import com.example.cinechord.Exception.BadRequestException;
import com.example.cinechord.Repository.ContactRepository;
import com.example.cinechord.Service.ContactService;
import com.example.cinechord.Service.MailService;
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

        // 1) DB-ə yazmaq (Olduğu kimi qalır)
        Contact contact = contactMapper.toEntity(contactRequestDto);
        contactRepository.save(contact);
        log.info("Contact saved to DB from: {}", contactRequestDto.getEmail());

        // 2) Mail məlumatlarını hazırlamaq
        String subject = buildSubject(contactRequestDto);
        String content = buildContent(contactRequestDto);

        // Müştərinin emailini ayrıca götürürük
        String customerEmail = contactRequestDto.getEmail();

        // 3) Async qaydada mail göndərmək
        CompletableFuture.runAsync(() -> {
            try {
                // DÜZƏLİŞ: 4 parametri (customerEmail daxil olmaqla) göndəririk
                mailService.sendSimpleMail(recipientEmail, subject, content, customerEmail);

            } catch (Exception e) {
                log.error("Email sending process failed for user: {}", customerEmail, e);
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
        // Mətni biraz səliqəyə saldım, <br> HTML teqləri ilə, çünki MailService-də HTML kimi göndəririk
        return String.format("""
                <h3>🎬 CINECHORD CONTACT FORM</h3>
                <hr>
                <p><strong>👤 Ad:</strong> %s</p>
                <p><strong>📧 Email:</strong> %s</p>
                <p><strong>📰 Newsletter:</strong> %s</p>
                <br>
                <p><strong>💬 Mesaj:</strong></p>
                <p>%s</p>
                <hr>
                """,
                dto.getName(),
                dto.getEmail(),
                dto.isNewsletter() ? "Bəli" : "Xeyr",
                dto.getMessage().replace("\n", "<br>") // Mesajdakı yeni sətirləri HTML-ə çevirir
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

    @Override
    public List<ContactResponseDto> getContactInfos() {
       return contactRepository.findAll().stream()
                .map(contactMapper::toDto)
                .collect(Collectors.toList());

    }
}