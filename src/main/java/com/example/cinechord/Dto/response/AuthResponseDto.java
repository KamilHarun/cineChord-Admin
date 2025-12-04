package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {
    private String token; // JWT Token (Gələcəkdə istifadə etsək)
    private String username;
    private String role;
}