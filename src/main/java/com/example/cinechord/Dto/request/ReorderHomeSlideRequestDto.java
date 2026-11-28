package com.example.cinechord.Dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReorderHomeSlideRequestDto {

    @NotEmpty(message = "Ids must not be empty")
    private List<Long> ids;
}
