package com.example.cinechord.Dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestDto {

    @NotBlank(message = "İstifadəçi adı tələb olunur")
    private String username;

    @NotBlank(message = "Şifrə tələb olunur")
    private String password;
}
