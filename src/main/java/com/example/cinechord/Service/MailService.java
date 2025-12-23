package com.example.cinechord.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.awt.SystemColor.text;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    @Value("${brevo.api.key}")
    private String apiKey;

    // Railway-də bu mütləq 'harunov21@gmail.com' olmalıdır
    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    private final RestTemplate restTemplate = new RestTemplate();

    // DÜZƏLİŞ: 4-cü parametr (customerEmail) əlavə olundu
    public void sendSimpleMail(String to, String subject, String content, String customerEmail) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();

            // 1. GÖNDƏRƏN: Bu həmişə sənin təsdiqlənmiş mailin olacaq (Bloklanmamaq üçün)
            body.put("sender", Map.of(
                    "name", senderName,
                    "email", senderEmail
            ));

            // 2. QƏBUL EDƏN: Bu da sənsən (Admin)
            body.put("to", List.of(Map.of("email", to)));

            // 3. CAVAB ÜNVANI (REPLY-TO): Müştərinin maili bura yazılır!
            // Sən maili açıb cavab yazanda avtomatik müştəriyə gedəcək.
            body.put("replyTo", Map.of(
                    "email", customerEmail,
                    "name", "Müştəri"
            ));

            body.put("subject", subject);
            body.put("htmlContent", "<p>" + content + "</p>"); // HTML formatında göndəririk

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            String response = restTemplate.postForObject(
                    "https://api.brevo.com/v3/smtp/email",
                    request,
                    String.class
            );

            log.info("Email successfully sent to: {} | Reply-To: {} | Response: {}", to, customerEmail, response);

        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
            // Xətanı logda görmək üçün
        }
    }
}
