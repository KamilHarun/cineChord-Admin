package com.example.cinechord.Dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TeamMemberRequestDto {

    private Long id; // Update üçün
    private String name;
    private String nameAz;
    private String role;
    private String roleAz;
    private String bio;
    private String bioAz;
    private Integer displayOrder;
}
