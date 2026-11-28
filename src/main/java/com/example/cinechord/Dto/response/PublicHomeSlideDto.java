package com.example.cinechord.Dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PublicHomeSlideDto {     //For guest
    private Long id;
    private String title, subtitle, posterUrl, videoUrl;
    private Integer sortOrder;
}
