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
    private String description;
    private String iconClass;
    private String videoUrl;

    private List<String> bulletPoints;
    private List<String> processSteps;

//    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
//    private boolean isActive;
}
