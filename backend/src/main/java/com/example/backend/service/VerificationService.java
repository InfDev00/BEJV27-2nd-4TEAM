package com.example.backend.service;

import com.example.backend.model.dto.verification.RegionVerifyRequestDto;
import com.example.backend.model.dto.verification.VerificationResponseDto;

public interface VerificationService {
    // 동네 인증 : 좌표로 동네를 확인해서 저장 (다시 하면 덮어쓴다)
    VerificationResponseDto verifyRegion(Long memberId, RegionVerifyRequestDto request);

    // 내 동네 인증 정보
    VerificationResponseDto findRegion(Long memberId);
}
