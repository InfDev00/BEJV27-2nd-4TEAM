package com.example.backend.model.dto.post;

public record PostImageContentDto(
        byte[] bytes,
        String contentType
) {
}