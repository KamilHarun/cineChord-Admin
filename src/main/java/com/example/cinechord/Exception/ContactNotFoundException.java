package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class ContactNotFoundException extends RuntimeException {

    public ContactNotFoundException(String message) {
        super(message);
    }

    public ContactNotFoundException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
}
