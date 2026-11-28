package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(ErrorMessage errorMessage) {
        super(errorMessage.toString());
    }
}
