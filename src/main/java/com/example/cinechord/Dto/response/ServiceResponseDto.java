package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceResponseDto {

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
}
