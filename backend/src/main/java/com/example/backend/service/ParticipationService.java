package com.example.backend.service;

import com.example.backend.model.dto.ParticipationRequestDto;
import com.example.backend.model.dto.ParticipationResponseDto;

public interface ParticipationService {
    // 매칭 신청 (REQ-PST-007)
    ParticipationResponseDto apply(Long postId, Long memberId, ParticipationRequestDto request);
}
