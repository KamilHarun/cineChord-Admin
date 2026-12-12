package com.example.cinechord.Entity;

import com.example.cinechord.Enum.VideoStatus;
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
    private String title;
    private String slug;
    private String clientName;

    @Enumerated(EnumType.STRING)
    private WorkType category;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Media linkləri - Bunlar Cloudinary-dən gələn linklər olacaq
    private String videoUrl;         // Əsas video
    private String thumbnailUrl;     // Videonun ilk kadrı (.jpg)
    private String previewVideoUrl;  // Hover preview üçün (opsional)

    //VIDEO
    @Enumerated(EnumType.STRING)
    @Column(name = "video_status" , nullable = false , length = 20)
    private VideoStatus videoStatus;
    @Column(name = "video_renditions" , nullable = false , length = 20)
    private String videoRenditions;


    private String location;
    private String agency;
    private String productionYear;
    private Integer sortOrder;

    @Column(name = "hover_image_url")
    private String hoverImageUrl;

    @Builder.Default
    @Column(name = "is_featured")
    private boolean featured = false;

    @Builder.Default
    @Column(name = "is_active")
    private boolean active = true;

    @Builder.Default
    private boolean showInGallery = true;
}