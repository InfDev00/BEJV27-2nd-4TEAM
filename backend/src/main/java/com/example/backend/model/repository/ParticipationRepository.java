package com.example.backend.model.repository;

import com.example.backend.model.entity.Participation;
import com.example.backend.model.enums.ParticipationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

// 채팅 기능을 위한 임시 구현입니다.
@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    // 주선자를 제외한 참여자를 상태별로 조회합니다. n+1 문제 해결 목적으로 쿼리 직접 구현
    @Query("""
            SELECT p FROM Participation p
            JOIN FETCH p.member
            WHERE p.post.id = :postId
              AND p.isHost = false
              AND p.status = :status
            """)
    List<Participation> findGuestsByPostIdAndStatus(Long postId, ParticipationStatus status);
}
