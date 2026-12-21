package com.example.backend.model.dto.post;

import com.example.backend.model.enums.MatchType;
import com.example.backend.model.enums.PostStatus;

import java.time.LocalDateTime;

public record PostDetailResponseDto(
        Long postId,
        Long memberId,
        String nickname,
        MatchType matchType,
        String title,
        String content,
        String meetingPurpose,
        String region,
        String place,
        LocalDateTime meetAt,
        int maleCapacity,
        int femaleCapacity,
        PostStatus status,
        int fee,
        int viewCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime closedAt,
        long likeCount,
        boolean liked
) {
}