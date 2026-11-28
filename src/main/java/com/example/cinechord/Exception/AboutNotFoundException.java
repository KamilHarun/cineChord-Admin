package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class AboutNotFoundException extends RuntimeException {
    public AboutNotFoundException(String message) {
        super(message);
    }

    public AboutNotFoundException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }

}
