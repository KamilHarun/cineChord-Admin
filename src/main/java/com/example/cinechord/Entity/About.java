package com.example.cinechord.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Table(name = "about_page")
public class About extends BaseEntity {

    private String mainTitle;
    private String mainTitleAz;

    private String subTitle;
    private String subTitleAz;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreText;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreTextAz;

    @Column(columnDefinition = "TEXT")
    private String ourMissionText;

    @Column(columnDefinition = "TEXT")
    private String ourMissionTextAz;

    @Column(columnDefinition = "TEXT")
    private String ourApproachText;

    @Column(columnDefinition = "TEXT")
    private String ourApproachTextAz;

    private String address;
    private String addressAz;
    private String videoUrl;
    private String email;
    private String phone;

    // ✅ WHY CINECHORD FIELD-LƏRİ
    private String whyMediaUrl;
    private String whyMediaType; // "video" or "image"
    private String whyTitle;
    private String whyTitleAz;

    @Column(columnDefinition = "TEXT")
    private String whyDescription;

    @Column(columnDefinition = "TEXT")
    private String whyDescriptionAz;

    @OneToMany(mappedBy = "about", cascade = CascadeType.ALL)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<TeamMember> teamMembers = new ArrayList<>();
}

