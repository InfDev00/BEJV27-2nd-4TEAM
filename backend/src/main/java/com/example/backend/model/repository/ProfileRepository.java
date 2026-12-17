package com.example.backend.model.repository;

import com.example.backend.model.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    // 회원의 프로필 (아직 안 만들었을 수 있어서 Optional)
    Optional<Profile> findByMember_Id(Long memberId);
}
