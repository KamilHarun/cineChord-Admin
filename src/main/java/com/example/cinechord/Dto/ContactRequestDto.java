package com.example.cinechord.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContactRequestDto {

    private Long id;

    @NotBlank(message = "Ad boş ola bilməz")
    @Size(min = 2, max = 50, message = "Ad 2 ilə 50 simvol arasında olmalıdır")
    private String name;

    @NotBlank(message = "Email boş ola bilməz")
    @Email(message = "Düzgün email formatı daxil edin") // @ işarəsini yoxlayır
    private String email;

    @NotBlank(message = "Mesaj boş ola bilməz")
    @Size(min = 10, message = "Mesaj ən azı 10 simvol olmalıdır")
    private String message;

    private String senderMail;
    private String subject;

    private boolean newsletter;
}

