package com.example.backend.model.repository;

import com.example.backend.model.entity.Participation;
import com.example.backend.model.entity.ParticipationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    // 이 회원이 이 게시글에 신청한 적이 있는지
    Optional<Participation> findByPost_IdAndMember_Id(Long postId, Long memberId);

    // 신정자 목록 (주선자 제외, 먼저 신청한 순서)
    @EntityGraph(attributePaths = "member")
    List<Participation> findByPost_IdAndHostFalseOrderByCreatedAtAsc(Long postId);

    // 신청자 목록을 상태별로 (대기 / 수락 / 거절 / 취소)
    @EntityGraph(attributePaths = "member")
    List<Participation> findByPost_IdAndHostFalseAndStatusOrderByCreatedAtAsc(Long postId, ParticipationStatus status);
}
