package com.example.backend.model.dto;

import com.example.backend.model.entity.HostApplication;
import com.example.backend.model.enums.HostApplicationStatus;

import java.time.LocalDateTime;

public record HostApplicationResponseDto(String userName, String planName, String introduction,
                                         HostApplicationStatus status,
                                         Long reviewerId, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static HostApplicationResponseDto from(HostApplication h) {
        return new HostApplicationResponseDto(h.getMember().getNickname(), h.getSubscription().getPlan().getName(), h.getIntroduction(), h.getStatus(),
                h.getReviewer().getId(), h.getCreatedAt(), h.getUpdatedAt());
    }
}
