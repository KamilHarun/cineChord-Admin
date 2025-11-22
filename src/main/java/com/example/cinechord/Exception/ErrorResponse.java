package com.example.cinechord.Exception;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private int statusCode;
    private String path;
    private LocalDateTime timestamp;

    // 1. Ümumi xətalar üçün (UserNotFound və s.)
    private String message;

    // 2. Validasiya xətaları üçün (Form validation)
    private Map<String, String> validationErrors;
}


