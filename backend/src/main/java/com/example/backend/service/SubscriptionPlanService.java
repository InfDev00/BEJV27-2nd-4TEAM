package com.example.backend.service;

import com.example.backend.model.entity.PlanType;
import com.example.backend.model.dto.SubscriptionPlanResponse;
import com.example.backend.model.repository.SubscriptionPlanRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class SubscriptionPlanService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;

    // 상품 목록 조회
    public List<SubscriptionPlanResponse> findAll(PlanType planType) {
        var plans = (planType == null)
                ? subscriptionPlanRepository.findAllByActiveTrue()
                : subscriptionPlanRepository.findAllByPlanTypeAndActiveTrue(planType);

        return plans.stream()
                .map(SubscriptionPlanResponse::from)
                .toList();
    }
}
