package com.example.cinechord.Exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorMessage {

    USER_NOT_FOUND_EXCEPTION("User məlumatı tapılmadı: %s"),
    WORK_NOT_FOUND_EXCEPTION("Work məlumatı tapılmadı: %s"),
    SERVICE_NOT_FOUND_EXCEPTION("Service məlumatı tapılmadı: %s"),
    CONTACT_NOT_FOUND_EXCEPTION("Contact məlumatı tapılmadı: %s"),
    ABOUT_NOT_FOUND_EXCEPTION("About məlumatı tapılmadı: %s"), // YENİ

    MAIL_SEND_EXCEPTION("Email göndərilə bilmədi: %s"),
    INVALID_EMAIL_EXCEPTION("Düzgün olmayan email formatı: %s"),
    EMPTY_MESSAGE_EXCEPTION("Mesaj boş ola bilməz"),
    FILE_UPLOAD_EXCEPTION("Fayl yüklənə bilmədi: %s");

    private final String message;

    public String format(Object... args) {
        return String.format(this.message, args);
    }
}
