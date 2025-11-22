package com.example.cinechord.Exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorMessage {

    USER_NOT_FOUND_EXCEPTION ("User not found: %s"),
    WORK_NOT_FOUND_EXCEPTION ("Work not found: %s"),
    SERVICE_NOT_FOUND_EXCEPTION ("Service not found: %s"),
    CONTACT_NOT_FOUND_EXCEPTION ("Contact not found: %s");

    private final String message;

    public String format(Object... args) {
        return String.format(this.message, args);
    }
    }

