package com.example.cinechord.Dto.response;

import com.example.cinechord.Enum.WorkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkResponseDto {

    private Long id;
    private String title;
    private WorkType category;
    private String clientName;
    private String description;

    // Media linkləri (Frontend bunları src="..." içində işlədəcək)
    private String videoUrl;
    private String thumbnailMapUrl;
    private String previewVideoUrl;

    // Archive üçün lazım olanlar
    private String location;
    private String agency;
    private String productionYear;

    private boolean isFeatured;
    private boolean isActive;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

