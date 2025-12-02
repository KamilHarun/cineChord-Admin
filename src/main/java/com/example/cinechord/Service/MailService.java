package com.example.cinechord.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import static java.awt.SystemColor.text;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${spring.mail.password}")
    private String mailPassword;

    public void sendSimpleMail(String to, String subject, String content) {

        log.info("DEBUG: Attempting to connect with password length: {}", mailPassword.length());
        log.info("DEBUG: Password starts with: {}", mailPassword.substring(0, 3));
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("Email successfully sent to: {} from: {}", to, fromEmail);

        } catch (MailException e) {
            log.error("Failed to send email to: {}", to, e);
            throw e; // GlobalExceptionHandler tutacaq
        }
    }
}
