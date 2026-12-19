package com.example.backend.model.repository;

import com.example.backend.model.entity.Member;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    public boolean existsByEmail(String email);

    public boolean existsByNickname(String nickname);

    public boolean existsByPhone(String phone);

    public Optional<Member> findByEmail(String email);

    @Query("select m from Member m")
    public Slice<Member> findAllMembers(PageRequest request);
}