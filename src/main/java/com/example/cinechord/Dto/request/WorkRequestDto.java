package com.example.cinechord.Dto.request;

import com.example.cinechord.Enum.WorkType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkRequestDto {

    @NotBlank(message = "Başlıq (Title) mütləqdir")
    private String title;

    @NotNull(message = "Kateqoriya mütləqdir")
    private WorkType category;

    private String clientName;
    private String description;
    private String videoUrl;

    private boolean isFeatured;
    private boolean isActive;

    private String slug;
    private String location;
    private String agency;
    private String productionYear;
}
