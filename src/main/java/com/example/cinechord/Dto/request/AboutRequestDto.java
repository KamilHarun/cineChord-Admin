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
    private String subTitle;
    private String videoUrl;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreText;

    @Column(columnDefinition = "TEXT")
    private String ourMissionText;

    @Column(columnDefinition = "TEXT")
    private String ourApproachText;
    private MultipartFile videoFile;



    private String email;
    private String phone;
    private String address;
}
