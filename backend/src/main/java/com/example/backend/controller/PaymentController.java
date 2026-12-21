package com.example.backend.controller;

import com.example.backend.model.dto.payment.PaymentOrderResponseDto;
import com.example.backend.model.dto.payment.SubscriptionOrderRequestDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // 주문 생성
    @PostMapping("/subscriptions")
    public ResponseEntity<ApiResponse<PaymentOrderResponseDto>> createSubscriptionOrder(
            @AuthenticationPrincipal Long memberId,
            @RequestBody SubscriptionOrderRequestDto request
            ) {
        PaymentOrderResponseDto order = paymentService.createSubscriptionOrder(memberId, request.planId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("주문 생성 성공", order));



    }
}
