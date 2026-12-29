package com.example.cinechord.Dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BackstageItemRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    // Entity-dəki qayda ilə eynidir: əvvəl yanlış key DTO yoxlamasından keçib bazaya yazılanda 500 verirdi,
    // indi istəyi 400 (aydın mesajla) rədd edir
    @NotBlank(message = "Poster key is required")
    @Size(max = 500, message = "Poster key must not exceed 500 characters")
    @Pattern(regexp = "^backstage/posters/[A-Za-z0-9._-]+$", message = "Invalid poster key")
    private String posterKey;

    @NotBlank(message = "Brand is required")
    @Size(max = 150, message = "Brand must not exceed 150 characters")
    private String brand;

    @NotNull(message = "Sort order is required")
    @Min(value = 0, message = "Sort order cannot be negative")
    private Integer sortOrder;

    private boolean published;

    @NotBlank(message = "Video key is required")
    @Size(max = 500, message = "Video key must not exceed 500 characters")
    @Pattern(regexp = "^backstage/videos/[A-Za-z0-9._-]+$", message = "Invalid video key")
    private String videoKey;
}