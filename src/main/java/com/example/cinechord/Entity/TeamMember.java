package com.example.cinechord.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "team_members")
public class TeamMember extends BaseEntity implements Serializable {

    private String name;
    private String nameAz;
    private String nameRu;

    private String role;
    private String roleAz;
    private String roleRu;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(columnDefinition = "TEXT")
    private String bioAz;

    // Əvvəl TEXT yox idi (yalnız varchar(255)): uzun rus mətni saxlananda xəta verə bilərdi
    @Column(name = "bio_ru", columnDefinition = "TEXT")
    private String bioRu;

    private String imageUrl;
    private Integer displayOrder;

    // @Data hər iki istiqamətdə (About <-> TeamMember) toString/equals/hashCode yaradırdı:
    // lazy əlaqə yüklənəndə sonsuz dövr (StackOverflowError) və ya LazyInitializationException riski.
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "about_id")
    private About about;
}