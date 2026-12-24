package com.example.backend.model.repository;

import com.example.backend.model.entity.Block;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BlockRepository extends JpaRepository<Block, Long> {

    // 차단 여부 확인
    boolean existsByBlocker_IdAndBlockedUser_Id(Long blockerId, Long blockedId);

    // 차단 해제할 행 찾기
    Optional<Block> findByBlocker_IdAndBlockedUser_Id(Long blockerId, Long blockedId);

    // 내 차단 목록 (blockedUser 를 fetch join 해서 닉네임 조회 시 N+1 방지)
    @EntityGraph(attributePaths = "blockedUser")
    List<Block> findAllByBlocker_IdOrderByCreatedAtDescIdDesc(Long blockerId);

    // 내가 차단한 회원 번호들
    @Query("SELECT b.blockedUser.id FROM Block b WHERE b.blocker.id = :blockerId")
    Set<Long> findBlockedIds(@Param("blockerId") Long blockerId);

    // 이 회원을 차단한 회원 번호들
    @Query("SELECT b.blocker.id FROM Block b WHERE b.blockedUser.id = :blockedId")
    Set<Long> findBlockerIds(@Param("blockedId") Long blockedId);
}
