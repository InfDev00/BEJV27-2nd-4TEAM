package com.example.backend.model.repository;

import com.example.backend.model.entity.Subscription;
import com.example.backend.model.enums.PlanType;
import com.example.backend.model.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // 회원이 이용하는 상품 종류 확인
    boolean existsByMember_IdAndPlan_PlanTypeAndStatusAndEndAtAfter(
            Long memberId, PlanType planType, SubscriptionStatus status, LocalDateTime now);

    // 구독 정보 불러오기
    @EntityGraph(attributePaths = "plan")
    List<Subscription> findAllByMember_IdAndStatusAndEndAtAfterOrderByEndAtAsc(
            Long memberId, SubscriptionStatus status, LocalDateTime now);
}
