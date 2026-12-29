package com.example.cinechord.Dto.request;

import com.example.cinechord.Enum.WorkType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkRequestDto {

    @NotBlank(message = "Başlıq mütləqdir")
    private String title;

    @NotNull(message = "Kateqoriya mütləqdir")
    private WorkType category;

    private String clientName;
    private String description;

    // Əgər admin hazır link qoymaq istəsə:
    private String videoUrl;

    private String hoverImageUrl;

    // Əgər admin fayl yükləyirsə:
    private MultipartFile videoFile;

    private String location;
    private String agency;
    private String productionYear;
    private Integer sortOrder;
    private boolean featured;
    private boolean active;

    // null = dəyişmə (admin formu göndərmirsə qalereya statusu pozulmasın)
    private Boolean showInGallery;
}