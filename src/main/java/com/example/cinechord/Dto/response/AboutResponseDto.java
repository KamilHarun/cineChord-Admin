package com.example.cinechord.Dto.response;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AboutResponseDto {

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
    private String videoUrl;
    // ✅ Why CineChord - sadəcə media
    private String whyMediaUrl;
    private String whyMediaType;
    private String whyTitle;
    private String whyTitleAz;
    private String whyDescription;
    private String whyDescriptionAz;

    // ✅ Team Members
    private List<TeamMemberResponseDto> teamMembers;

}
