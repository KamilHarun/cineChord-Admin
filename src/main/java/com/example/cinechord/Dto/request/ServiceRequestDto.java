package com.example.cinechord.Dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceRequestDto {

    @NotBlank(message = "Xidmət adı boş ola bilməz")
    private String title;

    private String description;

    @NotBlank(message = "İkon klassı (FontAwesome) yazılmalıdır")
    private String iconClass;

    private String videoUrl;
    private MultipartFile videoFile;

    private List<String> bulletPoints;
    private List<String> processSteps;

//    private Integer sortOrder;
//    private boolean isActive;
}
