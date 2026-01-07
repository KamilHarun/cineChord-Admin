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

    private String mainTitle; // İngilizce
    private String mainTitleAz; // Azerbaycan ← YENİ

    private String subTitle; // İngilizce
    private String subTitleAz; // Azerbaycan ← YENİ

    @Column(columnDefinition = "TEXT")
    private String whoWeAreText; // İngilizce

    @Column(columnDefinition = "TEXT")
    private String whoWeAreTextAz; // Azerbaycan ← YENİ

    @Column(columnDefinition = "TEXT")
    private String ourMissionText; // İngilizce

    @Column(columnDefinition = "TEXT")
    private String ourMissionTextAz; // Azerbaycan ← YENİ

    @Column(columnDefinition = "TEXT")
    private String ourApproachText; // İngilizce

    @Column(columnDefinition = "TEXT")
    private String ourApproachTextAz; // Azerbaycan ← YENİ

    private String address; // İngilizce
    private String addressAz; // Azerbaycan ← YENİ
    private String videoUrl;
    private String email;
    private String phone;
    private String whyMediaUrl;
    private String whyMediaType; // "video" or "image"
    private String whyTitle;
    private String whyTitleAz;

    @OneToMany( mappedBy = "about", cascade = CascadeType.ALL)
    @OrderBy("displayOrder ASC")
    private List<TeamMember> teamMembers = new ArrayList<>();


}
