package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class WorkNotFoundException extends RuntimeException{

    public WorkNotFoundException(String message) {
        super(message);
    }

    public WorkNotFoundException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
}
