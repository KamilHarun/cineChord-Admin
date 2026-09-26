package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BackstageItemResponseDto {
    private Long id;

    private String title;
    private String posterKey;
    private String brand;
    private int sortOrder;
    private boolean published;
    private String videoKey;
}
