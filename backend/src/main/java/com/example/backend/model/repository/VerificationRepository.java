package com.example.backend.model.repository;

import com.example.backend.model.entity.Verification;
import com.example.backend.model.enums.VerifyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationRepository extends JpaRepository<Verification, Long> {

    // 회원당 인증 종류별로 한 줄 (UNIQUE)
    Optional<Verification> findByMember_IdAndVerifyType(Long memberId, VerifyType verifyType);
}
