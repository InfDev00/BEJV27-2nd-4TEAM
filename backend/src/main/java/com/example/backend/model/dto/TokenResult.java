package com.example.backend.model.dto;

public record TokenResult(String accessToken, String refreshToken, MemberResponseDto user) {
}
