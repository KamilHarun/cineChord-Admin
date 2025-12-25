package com.example.cinechord.Entity;

import com.example.cinechord.Config.StringListConverter;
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

    @Column(name = "title_az")
    private String titleAz;

    // ======================
    // DESCRIPTIONS
    // ======================

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "description_az", columnDefinition = "TEXT")
    private String descriptionAz;

    // ======================
    // VIDEO
    // ======================

    private String videoUrl;

    // ======================
    // BULLET POINTS
    // ======================

    @Convert(converter = StringListConverter.class)
    @Column(name = "bullet_points", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> bulletPoints = new ArrayList<>();

    @Convert(converter = StringListConverter.class)
    @Column(name = "bullet_points_az", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> bulletPointsAz = new ArrayList<>();

    // ======================
    // PROCESS STEPS
    // ======================

    @Convert(converter = StringListConverter.class)
    @Column(name = "process_steps", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> processSteps = new ArrayList<>();

    @Convert(converter = StringListConverter.class)
    @Column(name = "process_steps_az", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> processStepsAz = new ArrayList<>();
}

