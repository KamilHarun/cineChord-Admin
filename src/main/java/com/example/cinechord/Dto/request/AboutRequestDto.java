package com.example.cinechord.Dto.request;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AboutRequestDto {

    private String mainTitle;
    private String mainTitleAz;

    private String subTitle;
    private String subTitleAz;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreText;
    @Column(columnDefinition = "TEXT")
    private String whoWeAreTextAz;

    @Column(columnDefinition = "TEXT")
    private String ourMissionText;
    @Column(columnDefinition = "TEXT")
    private String ourMissionTextAz;

    @Column(columnDefinition = "TEXT")
    private String ourApproachText;
    @Column(columnDefinition = "TEXT")
    private String ourApproachTextAz;

    private String address;
    private String addressAz;
    private String email;
    private String phone;

    // ✅ WHY CINECHORD FIELD-LƏRİ
    private String whyTitle;
    private String whyTitleAz;

    @Column(columnDefinition = "TEXT")
    private String whyDescription;
    @Column(columnDefinition = "TEXT")
    private String whyDescriptionAz;
    private MultipartFile whyMediaFile;
    private String whyMediaType;
    private String whyMediaUrl;
    private String videoUrl;
}
