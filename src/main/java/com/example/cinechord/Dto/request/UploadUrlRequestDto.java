package com.example.cinechord.Dto.request;

import com.example.cinechord.Enum.Kind;
import com.example.cinechord.Enum.UploadKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadUrlRequestDto {

    @NotNull(message = "Kind is required")
    private UploadKind kind;
    @NotBlank(message = "File name is required")
    @Size(max = 255, message = "File name must not exceed 255 characters")
    private String fileName;

    @NotBlank(message = "Content type is required")
    private String contentType;
}

