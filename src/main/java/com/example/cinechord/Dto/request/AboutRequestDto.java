package com.example.cinechord.Dto.request;

import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AboutRequestDto {
    // COMMON / MEDIA FIELDS
    private String videoUrl;

    @Email(message = "Düzgün email formatı daxil edin")
    private String email;

    private String phone;

    private String whyMediaUrl;
    private String whyMediaType; // "video" or "image"

    @Valid
    private List<TeamMemberRequestDto> teamMembers;

    // ENGLISH (EN)
    @NotBlank(message = "English main title is required")
    private String mainTitle;

    private String subTitle;
    private String whoWeAreText;
    private String ourMissionText;
    private String ourApproachText;
    private String address;
    private String whyTitle;
    private String whyDescription;

    // AZERBAIJANI (AZ)
    @NotBlank(message = "Azərbaycan dili əsas başlıq mütləqdir")
    private String mainTitleAz;

    private String subTitleAz;
    private String whoWeAreTextAz;
    private String ourMissionTextAz;
    private String ourApproachTextAz;
    private String addressAz;
    private String whyTitleAz;
    private String whyDescriptionAz;

    // RUSSIAN (RU)
    @NotBlank(message = "Русский главный заголовок обязателен")
    private String mainTitleRu;

    private String subTitleRu;
    private String whoWeAreTextRu;
    private String ourMissionTextRu;
    private String ourApproachTextRu;
    private String addressRu;
    private String whyTitleRu;
    private String whyDescriptionRu;
}
