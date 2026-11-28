package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class HomeSlideNotFoundException extends RuntimeException {
    public HomeSlideNotFoundException(String message) {
        super(message);
    }

    public HomeSlideNotFoundException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
}
