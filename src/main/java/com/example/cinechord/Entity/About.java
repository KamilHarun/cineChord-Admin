package com.example.cinechord.Entity;

import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Table(name = "about_page")
public class About extends BaseEntity {

    // --- BAŞLIQ VƏ VİDEO ---
    private String mainTitle; // "OUR STORY"
    private String subTitle;  // "We are a story-first creative studio..."
    private String videoUrl;
    // Showreel videosu

    // --- BÖLMƏLƏR ---
    @Column(columnDefinition = "TEXT")
    private String whoWeAreText;

    @Column(columnDefinition = "TEXT")
    private String ourMissionText;

    @Column(columnDefinition = "TEXT")
    private String ourApproachText;

    // --- ƏLAQƏ MƏLUMATLARI (Footer və About səhifəsi üçün) ---
    private String email;
    private String phone;
    private String address;

    // Bu cədvəldə yalnız 1 sətir olmalıdır (Singleton məntiqi)
}
