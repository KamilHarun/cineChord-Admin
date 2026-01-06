package com.example.cinechord.Exception;

import lombok.Getter;

@Getter
public class TeamMemberNotFoundException extends RuntimeException {
    public TeamMemberNotFoundException(String message) {
        super(message);
    }
    public TeamMemberNotFoundException(ErrorMessage errorMessage) {
        super(errorMessage.getMessage());
    }
}
