package com.example.backend.service;

import com.example.backend.model.dto.SubscriptionResponseDto;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.model.enums.PlanType;
import com.example.backend.model.enums.SubscriptionStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final MemberRepository memberRepository;
    private final NotificationService notificationService;

    public boolean hasActiveSubscription(Long memberId, PlanType planType) {
        return subscriptionRepository.existsByMember_IdAndPlan_PlanTypeAndStatusAndEndAtAfter(
                memberId, planType, SubscriptionStatus.ACTIVE, LocalDateTime.now());
    }

    // 이용중인 구독 목록 조회
    public List<SubscriptionResponseDto> findMyActiveSubscriptions(Long memberId) {
        return subscriptionRepository.findAllByMember_IdAndStatusAndEndAtAfterOrderByEndAtAsc(
                        memberId, SubscriptionStatus.ACTIVE, LocalDateTime.now())
                .stream()
                .map(SubscriptionResponseDto::from)
                .toList();
    }

    // 구독 일괄 만료 처리
    @Transactional
    public int expireOverdue(LocalDateTime now) {
        // 만료된 주선자 권한 제거
        memberRepository.findExpireHosts(now).forEach(member -> {
            member.updateRole(MemberRole.USER);
            notificationService.notifyHostExpired(member);
        });

        return subscriptionRepository.expireOverdue(
                SubscriptionStatus.ACTIVE, SubscriptionStatus.EXPIRED, now);
    }
}
