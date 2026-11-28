package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException( ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
    public UserNotFoundException(String message) {
        super(message);
    }
}
