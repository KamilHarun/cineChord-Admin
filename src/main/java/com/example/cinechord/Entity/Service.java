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

    @Column(nullable = false , name = "titleAz")
    private String titleAz; // Azerbaycan

    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(columnDefinition = "TEXT" , name = "descriptionAz")
    private String descriptionAz; // Azerbaycan

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_bullet_points", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "point")
    @Builder.Default
    private List<String> bulletPoints = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_bullet_points_az", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "bulletPointsAz")
    @Builder.Default
    private List<String> bulletPointsAz = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_steps", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "step")
    @Builder.Default
    private List<String> processSteps = new ArrayList<>();
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_steps_az", joinColumns = @JoinColumn(name = "service_id"))
    @Builder.Default
    private List<String> processStepsAz = new ArrayList<>(); // Azerbaycan

}
