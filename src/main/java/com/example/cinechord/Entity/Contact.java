package com.example.cinechord.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "messages")
public class Contact extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    private boolean newsletterSubscribed; // Checkbox

    // --- ADMIN ÜÇÜN ---
    private boolean IsRead = false; // Oxundu/Oxunmadı statusu

    @Column(columnDefinition = "TEXT")
    private String adminNotes; // Sizin öz qeydiniz (məs: "Müştəri ilə danışıldı")
}
