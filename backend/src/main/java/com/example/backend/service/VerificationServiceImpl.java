package com.example.backend.service;

import com.example.backend.client.KakaoLocalClient;
import com.example.backend.model.dto.verification.RegionVerifyRequestDto;
import com.example.backend.model.dto.verification.VerificationResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Verification;
import com.example.backend.model.enums.VerificationStatus;
import com.example.backend.model.enums.VerifyType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.VerificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class VerificationServiceImpl implements VerificationService {

    private final VerificationRepository verificationRepository;
    private final MemberRepository memberRepository;
    private final KakaoLocalClient kakaoLocalClient;

    @Autowired
    public VerificationServiceImpl(VerificationRepository verificationRepository,
                                   MemberRepository memberRepository,
                                   KakaoLocalClient kakaoLocalClient) {
        this.verificationRepository = verificationRepository;
        this.memberRepository = memberRepository;
        this.kakaoLocalClient = kakaoLocalClient;
    }

    // 외부 API를 기다리는 동안 DB 커넥션을 잡지 않도록 일부로 @Transactional 을 붙이지 않는다
    @Override
    public VerificationResponseDto verifyRegion(Long memberId, RegionVerifyRequestDto request) {
        if (request.latitude() == null || request.longitude() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "위치 정보가 없습니다.");
        }

        double latitude = request.latitude();
        double longitude = request.longitude();

        // 대한민국 밖 좌표는 카카오에 묻기 전에 거른다
        if (latitude < 33 || latitude > 39 || longitude < 124 || longitude > 132) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "국내 위치만 인증할 수 있습니다.");
        }

        // 1. 카카오로 동네 이름 확인
        String regionName = kakaoLocalClient.findRegionName(latitude, longitude);

        // 2. 저장 : 이미 인증했으면 같은 줄을 덮어쓴다
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."));

        Verification verification = verificationRepository
                .findByMember_IdAndVerifyType(memberId, VerifyType.REGION)
                .orElseGet(() -> Verification.builder()
                        .member(member)
                        .verifyType(VerifyType.REGION)
                        .build());

        verification.setStatus(VerificationStatus.VERIFIED);
        verification.setVerifiedValue(regionName);
        verification.setVerifiedAt(LocalDateTime.now());

        return VerificationResponseDto.from(verificationRepository.save(verification));
    }

    @Override
    @Transactional
    public VerificationResponseDto findRegion(Long memberId) {
        return verificationRepository.findByMember_IdAndVerifyType(memberId, VerifyType.REGION)
                .map(VerificationResponseDto::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "동네 인증 내역이 없습니다."));
    }
}
