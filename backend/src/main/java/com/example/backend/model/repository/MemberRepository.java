package com.example.backend.model.repository;

import com.example.backend.model.entity.Member;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    public boolean existsByEmail(String email);

    public boolean existsByNickname(String nickname);

    public boolean existsByPhone(String phone);

    public Optional<Member> findByEmail(String email);

    @Query("select m from Member m")
    public Slice<Member> findAllMembers(PageRequest request);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Member m SET m.role = USER
        WHERE m.role = HOST AND NOT EXISTS (
            SELECT 1 FROM Subscription s
            WHERE s.member = m AND s.plan.planType = HOST
            AND s.status = ACTIVE AND s.endAt > :now
        )
""")
    int revokeExpireHosts(LocalDateTime now);
}