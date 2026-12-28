package com.example.backend.model.dto.post;

import com.example.backend.model.enums.MatchType;
import com.example.backend.model.enums.PostStatus;

public record PostSearchRequestDto(
        MatchType matchType,
        PostStatus status,
        String region,
        String keyword,
        Boolean mine
) {
}