package com.example.cinechord.Dto;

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

    @NotBlank(message = "İşin başlığı (Title) mütləqdir")
    private String title;

    @NotNull(message = "Kateqoriya seçilməlidir")
    private WorkType category; // Enum null ola bilməz

    // Client adı opsional ola bilər, ona görə @NotBlank qoymuruq
    private String clientName;

    private String description;

//    @NotBlank(message = "Video URL mütləqdir") // Arxiv üçün də lazımdır
    private String videoUrl;
    private MultipartFile videoFile;

    private boolean isFeatured;

    private String slug; // URL üçün: "abb-tam-genc" (SEO)
    private String location;
    private String agency;
    private String productionYear;
}
