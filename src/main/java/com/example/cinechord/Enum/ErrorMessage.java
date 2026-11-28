package com.example.cinechord.Enum;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorMessage {

    USER_NOT_FOUND_EXCEPTION("User məlumatı tapılmadı: %s"),

    // Work
    WORK_NOT_FOUND_EXCEPTION("Work məlumatı tapılmadı: %s"),

    // Service
    SERVICE_NOT_FOUND_EXCEPTION("Service məlumatı tapılmadı: %s"),

    // Contact
    CONTACT_NOT_FOUND_EXCEPTION("Contact məlumatı tapılmadı: %s"),

    // About
    ABOUT_NOT_FOUND_EXCEPTION("About məlumatı tapılmadı: %s"),

    //  Team Member
    TEAM_MEMBER_NOT_FOUND_EXCEPTION("Komanda üzvü tapılmadı (ID: %s)"),

    //  HomeSlide
    HOME_SLIDE_NOT_FOUND_EXCEPTION ("Home Slide tapılmadı"),
    INVALID_CONTENT_TYPE("Yanlış fayl tipi: %s"),
    FILE_NAME_REQUIRED("Fayl adı tələb olunur"),

    //  File Operations
    FILE_UPLOAD_EXCEPTION("Fayl yüklənə bilmədi: %s"),
    VIDEO_UPLOAD_EXCEPTION("Video yüklənə bilmədi: %s"),
    IMAGE_UPLOAD_EXCEPTION("Şəkil yüklənə bilmədi: %s"),
    FILE_DELETE_EXCEPTION("Fayl silinə bilmədi: %s"),

    //  Validation
    VALIDATION_ERROR("Validasiya xətası: %s"),
    INVALID_MEDIA_TYPE("Yanlış media tipi. Yalnız 'video' və ya 'image' qəbul edilir"),
    FILE_REQUIRED("Fayl tələb olunur: %s"),
    EMPTY_FILE("Fayl boş ola bilməz"),

    // Email
    MAIL_SEND_EXCEPTION("Email göndərilə bilmədi: %s"),
    INVALID_EMAIL_EXCEPTION("Düzgün olmayan email formatı: %s"),
    EMPTY_MESSAGE_EXCEPTION("Mesaj boş ola bilməz");

    private final String message;

    public String format(Object... args) {
        return String.format(this.message, args);
    }
}
