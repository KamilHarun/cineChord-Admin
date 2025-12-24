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
    private String title;

    private String videoUrl;

    // DÜZƏLİŞ 1: name = "title_az" edin (titleAz yox)
    @Column(nullable = false, name = "title_az")
    private String titleAz;

    @Column(columnDefinition = "TEXT")
    private String description;

    // DÜZƏLİŞ 2: name = "description_az" edin
    @Column(columnDefinition = "TEXT", name = "description_az")
    private String descriptionAz;

    // --- Siyahılar (Ayrı cədvəllər olacaq) ---

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_bullet_points", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "point")
    @Builder.Default
    private List<String> bulletPoints = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_bullet_points_az", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "point_az") // Buranı da point_az etmək məsləhətdir
    @Builder.Default
    private List<String> bulletPointsAz = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_steps", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "step")
    @Builder.Default
    private List<String> processSteps = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_steps_az", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "step_az") // DÜZƏLİŞ 3: Bu sətir sizdə yox idi, əlavə edin
    @Builder.Default
    private List<String> processStepsAz = new ArrayList<>();
}
