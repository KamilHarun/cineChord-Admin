package com.example.cinechord.Exception;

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
