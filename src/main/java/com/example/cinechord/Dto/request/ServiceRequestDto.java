package com.example.cinechord.Dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class ServiceRequestDto {

    private Long id;
    private String title;
    private String titleAz;

    private String description;
    private String descriptionAz;

    private List<String> bulletPoints;
    private List<String> bulletPointsAz;

    private List<String> processSteps;
    private List<String> processStepsAz;
    private String iconClass;
    private String videoUrl;
    private MultipartFile videoFile;

}
