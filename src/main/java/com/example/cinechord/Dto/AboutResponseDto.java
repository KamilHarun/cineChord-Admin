package com.example.cinechord.Dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AboutResponseDto {

    private String mainTitle;
    private String subTitle;
    private String videoUrl;  // Showreel videosu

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



}
