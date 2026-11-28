package com.example.cinechord.Exception;
import com.example.cinechord.Enum.ErrorMessage;
import lombok.Getter;

@Getter
public class FileDeleteException extends RuntimeException {

    public FileDeleteException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }

    public FileDeleteException(String message) {
        super(message);
    }

    public FileDeleteException(ErrorMessage errorMessage, Throwable cause) {
        super(errorMessage.getMessage(), cause);
    }

    public FileDeleteException(String message, Throwable cause) {
        super(message, cause);
    }
}
