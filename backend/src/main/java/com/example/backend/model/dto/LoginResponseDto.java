package com.example.backend.model.dto;

public record LoginResponseDto(String accessToken, MemberResponseDto user) {
}
