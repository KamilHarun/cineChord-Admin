package com.example.cinechord.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Data
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Table(name = "home_slides")
public class HomeSlide extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 150)
    private String subtitle;

    @Column(nullable = false, length = 500)
    private String posterKey;

    @Column(length = 500)
    private String videoKey;

    @Column(nullable = false)
    private Integer sortOrder;

    @Column(nullable = false)
    private boolean published;


}
