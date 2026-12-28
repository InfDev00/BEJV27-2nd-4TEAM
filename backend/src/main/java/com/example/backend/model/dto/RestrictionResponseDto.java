package com.example.backend.model.dto;

import com.example.backend.model.entity.MemberRestriction;

import java.time.LocalDateTime;

public record RestrictionResponseDto(Long id, Long memberId, String nickname, Long reportId, String reason,
                                     LocalDateTime startAt, LocalDateTime endAt, boolean active) {

    public static RestrictionResponseDto from(MemberRestriction restriction, LocalDateTime now) {
        Long reportId = restriction.getReport() == null ? null : restriction.getReport().getId();
        return new RestrictionResponseDto(restriction.getId(), restriction.getMember().getId(),
                restriction.getMember().getNickname(), reportId, restriction.getReason(),
                restriction.getStartAt(), restriction.getEndAt(), restriction.isActiveAt(now));
    }
}
