package com.example.cinechord.Dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HomeSlideRequestDto {

    private String title;

    @Size(max = 150, message = "Subtitle must not exceed 150 characters")
    private String subtitle;

    @NotBlank(message = "Poster key is required")
    @Pattern(regexp = "^home-slides/(videos|posters)/[A-Za-z0-9._-]+$", message = "Invalid poster key")
    private String posterKey;

    @NotBlank(message = "Video key is required")
    @Pattern(regexp = "^home-slides/(videos|posters)/[A-Za-z0-9._-]+$", message = "Invalid video key")
    private String videoKey;

    @Min(value = 0, message = "Sort order cannot be negative")
    private Integer sortOrder;

    private boolean published;
}
