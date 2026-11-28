package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HomeSlideResponseDto {    //for Admin
    private Long id;
    private String title, subtitle;
    private String posterKey, videoKey;
    private String posterUrl, videoUrl;
    private Integer sortOrder;
    private boolean published;
}