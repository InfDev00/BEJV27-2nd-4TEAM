package com.example.backend.model.repository;

import com.example.backend.model.dto.ProfileDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<ProfileDto, Long> {
    // 회원의 프로필 (아직 안 만들었을 수 있어서 Optional)
    Optional<ProfileDto> findByMember_Id(Long memberId);
}
