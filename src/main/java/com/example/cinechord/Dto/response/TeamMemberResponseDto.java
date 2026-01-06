package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamMemberResponseDto {
    private Long id;
    private String name;
    private String role;
    private String bio;
    private String imageUrl;
    private Integer displayOrder;
}
