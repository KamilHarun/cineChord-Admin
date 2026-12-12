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

    @Column(columnDefinition = "TEXT")
    private String mainTitle;
    @Column(name = "main_title_az")
    private String mainTitleAz;
    @Column(name = "main_title_ru")
    private String mainTitleRu;

    private String subTitle;
    @Column(name = "sub_title_az")
    private String subTitleAz;
    @Column(name = "sub_title_ru")
    private String subTitleRu;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreText;

    @Column(columnDefinition = "TEXT")
    private String whoWeAreTextAz;
    @Column(name = "who_we_are_text_ru")
    private String whoWeAreTextRu;

    @Column(columnDefinition = "TEXT")
    private String ourMissionText;

    @Column(columnDefinition = "TEXT")
    private String ourMissionTextAz;

    @Column(name = "our_mission_text_ru")
    private String ourMissionTextRu;

    @Column(columnDefinition = "TEXT")
    private String ourApproachText;

    @Column(columnDefinition = "TEXT")
    private String ourApproachTextAz;

    @Column(name = "our_approach_text_ru")
    private String ourApproachTextRu;

    private String address;
    private String addressAz;
    private String addressRu;
    private String videoUrl;
    private String email;
    private String phone;

    // ✅ WHY CINECHORD FIELD-LƏRİ
    private String whyMediaUrl;
    private String whyMediaType; // "video" or "image"
    private String whyTitle;
    private String whyTitleAz;
    private String whyTitleRu;

    @Column(columnDefinition = "TEXT")
    private String whyDescription;

    @Column(columnDefinition = "TEXT")
    private String whyDescriptionAz;

    @Column(name = "why_description_ru")
    private String whyDescriptionRu;

    @OneToMany(mappedBy = "about", cascade = CascadeType.ALL)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<TeamMember> teamMembers = new ArrayList<>();
}

