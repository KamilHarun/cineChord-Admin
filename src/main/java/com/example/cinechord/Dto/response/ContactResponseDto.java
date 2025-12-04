package com.example.cinechord.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContactResponseDto {

    private Long id;
    private String name;
    private String email;
    private String message;
    private boolean newsletter;

    private boolean isRead; // Oxunub-oxunmadığını bilmək üçün
    private LocalDateTime createdAt;// Mesajın nə vaxt gəldiyi
    private  LocalDateTime updatedAt;
}
