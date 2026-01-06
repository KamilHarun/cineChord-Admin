package com.example.cinechord.Exception;

import lombok.Getter;

@Getter
public class FileUploadException extends RuntimeException {

    public FileUploadException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }

    public FileUploadException(String message) {
        super(message);
    }

    public FileUploadException(ErrorMessage errorMessage, Throwable cause) {
        super(errorMessage.getMessage(), cause);
    }

    public FileUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}