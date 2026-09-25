package com.example.cinechord.Dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PublicBackstageItemDto {

    private String title;
    private String brand;
    private String videoUrl;
    private String posterUrl;
    private int sortOrder;
}
