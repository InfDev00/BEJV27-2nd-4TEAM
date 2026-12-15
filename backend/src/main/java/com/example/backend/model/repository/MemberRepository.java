package com.example.backend.model.repository;

import com.example.backend.model.dto.MemberDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<MemberDto, Long> {
    // 로그인
    Optional<MemberDto> findByEmail(String email);

    // 회원가입 중복 확인
    boolean existsByEmail(String email);
    boolean existsByNickname(String nickname);
    boolean existsByPhone(String phone);
}
