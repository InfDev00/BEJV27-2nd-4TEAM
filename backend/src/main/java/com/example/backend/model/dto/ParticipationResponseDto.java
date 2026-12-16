package com.example.backend.model.dto;

import com.example.backend.model.entity.Participation;
import com.example.backend.model.entity.ParticipationStatus;

import java.time.LocalDateTime;

public record ParticipationResponseDto(Long id,
                                       Long postId,
                                       Long memberId,
                                       String nickname,
                                       String message,
                                       ParticipationStatus status,
                                       LocalDateTime createdAt) {

    public static ParticipationResponseDto from(Participation participation) {
        return new ParticipationResponseDto(
                participation.getId(),
                participation.getPost().getId(),
                participation.getMember().getId(),
                participation.getMember().getNickname(),
                participation.getMessage(),
                participation.getStatus(),
                participation.getCreatedAt()
        );
    }
}
