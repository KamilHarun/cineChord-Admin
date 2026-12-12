package com.example.cinechord.Enum;

public enum VideoStatus {
    NONE,        // R2 videosu deyil və ya emal lazım deyil
    PENDING,     // queue-da gözləyir
    PROCESSING,  // ffmpeg işləyir
    READY,       // keyfiyyət variantları hazırdır
    FAILED       // emal alınmadı
}
