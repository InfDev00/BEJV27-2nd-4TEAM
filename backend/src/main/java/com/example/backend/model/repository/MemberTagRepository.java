package com.example.backend.model.repository;

import com.example.backend.model.entity.MemberTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemberTagRepository extends JpaRepository<MemberTag, Long> {
    // 회원이 고른 태그 목록 (member 필드 안의 id 로 찾는다)
    List<MemberTag> findByMember_Id(Long memberId);
}
