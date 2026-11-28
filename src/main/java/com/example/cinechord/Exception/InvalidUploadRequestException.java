package com.example.cinechord.Exception;

import com.example.cinechord.Enum.ErrorMessage;

public class InvalidUploadRequestException extends RuntimeException{
    public InvalidUploadRequestException(String message) {
        super(message);
    }
    public InvalidUploadRequestException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
}
