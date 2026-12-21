package com.example.backend.service;

import com.example.backend.model.dto.payment.PaymentOrderResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Payment;
import com.example.backend.model.entity.SubscriptionPlan;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PaymentRepository;
import com.example.backend.model.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private static final String SUBSCRIPTION_ORDER_PREFIX = "SUB_";

    private final PaymentRepository paymentRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final MemberRepository memberRepository;
    private final SubscriptionService subscriptionService;

    @Transactional
    public PaymentOrderResponseDto createSubscriptionOrder(Long memberId, Long planId) {
        // 1. 상품 존재 확인
        SubscriptionPlan plan = subscriptionPlanRepository.findById(planId)
                .filter(SubscriptionPlan::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "판매 중인 상품이 아닙니다."));

        // 2. 중복 결제 방지
        if (subscriptionService.hasActiveSubscription(memberId, plan.getPlanType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 이용중인 상품입니다.");
        }

        // 3. 주문 생성
        Member member = memberRepository.getReferenceById(memberId);
        Payment payment = Payment.forSubscription(member, plan, createOrderNo());
        paymentRepository.save(payment);

        return PaymentOrderResponseDto.from(payment);
    }

    private String createOrderNo() {
        return SUBSCRIPTION_ORDER_PREFIX + UUID.randomUUID().toString().replace("-", "");
    }
}
