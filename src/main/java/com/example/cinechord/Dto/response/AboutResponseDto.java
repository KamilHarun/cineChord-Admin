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
    private String emailAddress;
    private String phoneNumber;
    private String videoUrl;

}
