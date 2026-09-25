package com.example.cinechord.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "backstage_items")
public class BackstageItem  extends BaseEntity{


    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    @Pattern(regexp = "^backstage/posters/[A-Za-z0-9._-]+$", message = "Invalid poster key")
    private String posterKey;

    @Column(nullable = false, length = 150)
    private String brand;

    @Column(nullable = false)
    private Integer sortOrder;

    private boolean published;

    @Column(nullable = false, length = 500)
    @Pattern(regexp = "^backstage/videos/[A-Za-z0-9._-]+$", message = "Invalid video key")
    private String videoKey;
}
