package com.example.backend.model.repository;

import com.example.backend.model.dto.member.MemberTagDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemberTagRepository extends JpaRepository<MemberTagDto, Long> {
    // 회원이 고른 태그 목록 (member 필드 안의 id 로 찾는다)
    List<MemberTagDto> findByMember_Id(Long memberId);
}
