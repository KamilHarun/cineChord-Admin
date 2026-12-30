package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PublicHomeSlideDto {     //For guest
    private Long id;
    private String title, subtitle, posterUrl, videoUrl;
    private Integer sortOrder;
}
