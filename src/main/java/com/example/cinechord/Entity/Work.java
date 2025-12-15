package com.example.cinechord.Entity;

import com.example.cinechord.Enum.WorkType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "works")
public class Work extends BaseEntity {

    // --- ƏSAS MƏLUMATLAR ---
    @Column(nullable = false)
    private String title;

    @Column(unique = true)
    private String slug; // URL üçün: "abb-tam-genc" (SEO)

    private String clientName; // Məs: "ABB", "Bakcell"

    @Enumerated(EnumType.STRING)
    private WorkType category; // FILM, COMMERCIAL, CLIP

    @Column(columnDefinition = "TEXT")
    private String description; // İş haqqında qısa məlumat

    // --- MEDIA (Linklər) ---
    private String videoUrl;
    private String previewVideoUrl; // Works səhifəsində hover edəndə oynayan qısa video
    private String thumbnailUrl;     // Videonun şəkli (Poster)

    // --- ARCHIVE ÜÇÜN DETALLAR ---
    private String location;       // Məs: "Baku", "Global"
    private String agency;         // Məs: "INDEPENDENT"
    private String productionYear; // Məs: "2024"

    // --- İDARƏETMƏ ---
    private Integer sortOrder; // 1, 2, 3... (Sıralama)

    @Builder.Default
    @Column(name = "is_featured")
    private boolean featured = false;

    @Builder.Default
    @Column(name = "is_active")
    private boolean active = true;

    @Builder.Default
    private boolean showInGallery = true;
}