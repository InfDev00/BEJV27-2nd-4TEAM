package com.example.backend.model.dto;

import com.example.backend.model.entity.HostApplication;
import com.example.backend.model.enums.HostApplicationStatus;

import java.time.LocalDateTime;

public record HostApplicationResponseDto(Long id, String userName, String planName, String introduction,
                                         HostApplicationStatus status,
                                         Long reviewerId, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static HostApplicationResponseDto from(HostApplication h) {
        String planName = h.getSubscription() == null ? null : h.getSubscription().getPlan().getName();
        Long reviewerId = h.getReviewer() == null ? null : h.getReviewer().getId();

        return new HostApplicationResponseDto(h.getId(), h.getMember().getNickname(), planName, h.getIntroduction(),
                h.getStatus(), reviewerId, h.getCreatedAt(), h.getUpdatedAt());
    }
}
