package org.example.exception;

import lombok.Getter;

@Getter
public class IncorrectRequestException extends RuntimeException {
    public IncorrectRequestException(String message) {
        super(message);
    }
}
