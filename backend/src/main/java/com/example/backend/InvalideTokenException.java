package com.example.backend;

public class InvalideTokenException extends RuntimeException {
    public InvalideTokenException(String message) {
        super(message);
    }
}
