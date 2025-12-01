package com.example.cinechord.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "services")
public class Service extends BaseEntity {

    @Column(nullable = false)
    private String title; // Məs: "COMMERCIAL SHOOTING"

    @Column(columnDefinition = "TEXT")
    private String description;

    private String iconClass; // FontAwesome klassı: "fas fa-shopping-cart"

    private String videoUrl;  // Arxa planda oynayan video

    // --- SİYAHILAR (Postgres-də ayrı cədvəl kimi saxlayır) ---

    // Bullet List (<li>TV ads</li>)
    // ✅ @ElementCollection düzgün konfiqurasiyası
    @ElementCollection(fetch = FetchType.EAGER) // ← EAGER əlavə edin
    @CollectionTable(
            name = "service_bullet_points",
            joinColumns = @JoinColumn(name = "service_id")
    )
    @Column(name = "point")
    @Builder.Default
    private List<String> bulletPoints = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER) // ← EAGER əlavə edin
    @CollectionTable(
            name = "service_steps",
            joinColumns = @JoinColumn(name = "service_id")
    )
    @Column(name = "step")
    @Builder.Default
    private List<String> processSteps = new ArrayList<>();

//    private Integer sortOrder; // Səhifədə neçənci gəlsin
//
//    private boolean isActive = true;
}
