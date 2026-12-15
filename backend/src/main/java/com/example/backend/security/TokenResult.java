package com.example.backend.security;

import com.example.backend.model.dto.MemberResponseDto;

public record TokenResult(String accessToken, String refreshToken, MemberResponseDto user) {
}
