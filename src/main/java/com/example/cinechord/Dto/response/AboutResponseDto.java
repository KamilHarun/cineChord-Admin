package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AboutResponseDto {

    // EN (public API-də ?lang=az/ru olanda bu sahələrə həmin dilin mətni yazılır)
    private String mainTitle;
    private String subTitle;
    private String whoWeAreText;
    private String ourMissionText;
    private String ourApproachText;
    private String address;
    private String whyTitle;
    private String whyDescription;

    // AZ (admin paneli redaktə üçün bunları oxuyur)
    private String mainTitleAz;
    private String subTitleAz;
    private String whoWeAreTextAz;
    private String ourMissionTextAz;
    private String ourApproachTextAz;
    private String addressAz;
    private String whyTitleAz;
    private String whyDescriptionAz;

    // RU: əvvəl response-da yox idi, ona görə admin RU xanalarını həmişə boş görürdü
    // və hər "Saxla" RU məzmununu silirdi
    private String mainTitleRu;
    private String subTitleRu;
    private String whoWeAreTextRu;
    private String ourMissionTextRu;
    private String ourApproachTextRu;
    private String addressRu;
    private String whyTitleRu;
    private String whyDescriptionRu;

    // Ümumi
    private String email;
    private String phone;
    private String videoUrl;

    // Why CineChord media
    private String whyMediaUrl;
    private String whyMediaType;

    private List<TeamMemberResponseDto> teamMembers;
}