package com.example.cinechord.Dto.response;

import com.example.cinechord.Enum.VideoStatus;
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
    private String slug;
    private String clientName;
    private WorkType category;
    private String description;

    private String videoUrl;
    private String thumbnailUrl;
    private String previewVideoUrl;
    private String hoverImageUrl;

    private String location;
    private String agency;
    private String productionYear;
    private Integer sortOrder;
    private boolean featured;
    private boolean active;
    private VideoStatus videoStatus;
    private String videoRenditions;

}

