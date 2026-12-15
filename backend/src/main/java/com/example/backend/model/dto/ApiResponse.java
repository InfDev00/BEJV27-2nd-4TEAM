package com.example.backend.model.dto;

public record ApiResponse<T>(boolean isSuccess, String message, T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<Void> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
