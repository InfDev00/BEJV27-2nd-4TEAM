package com.example.backend.model.repository;

import com.example.backend.model.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<MemberEntity, Long> {
    // 댓글 구현을 위한 임시 생성입니다.
}
