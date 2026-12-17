package com.example.backend.exception;

public class InvalideTokenException extends RuntimeException {
    public InvalideTokenException(String message) {
        super(message);
    }
}
