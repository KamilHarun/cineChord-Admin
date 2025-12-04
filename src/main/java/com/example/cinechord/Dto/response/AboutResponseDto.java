package com.example.cinechord.Dto.response;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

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
    private MultipartFile videoFile;


    // --- ƏLAQƏ MƏLUMATLARI (Footer və About səhifəsi üçün) ---
    private String email;
    private String phone;
    private String address;



}
