package com.example.backend.model.dto;

public record ApiResponse<T>(boolean success, String message, T data) {

    // 성공 응답 팩토리 메서드
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    // 실패 응답, null 처리
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
