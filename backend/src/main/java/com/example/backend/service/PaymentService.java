package com.example.backend.service;

import com.example.backend.client.TossPaymentsClient;
import com.example.backend.model.dto.SubscriptionResponseDto;
import com.example.backend.model.dto.participation.ParticipationResponseDto;
import com.example.backend.model.dto.payment.PaymentConfirmRequestDto;
import com.example.backend.model.dto.payment.PaymentHistoryResponseDto;
import com.example.backend.model.dto.payment.PaymentOrderResponseDto;
import com.example.backend.model.dto.payment.TossConfirmResponseDto;
import com.example.backend.model.entity.*;
import com.example.backend.model.enums.PaymentStatus;
import com.example.backend.model.enums.PaymentType;
import com.example.backend.model.enums.PlanType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PaymentRepository;
import com.example.backend.model.repository.SubscriptionPlanRepository;
import com.example.backend.model.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private static final String SUBSCRIPTION_ORDER_PREFIX = "SUB_";
    private static final String PARTICIPATION_ORDER_PREFIX = "PART_";
    private static final String PARTICIPATION_ORDER_NAME = "미팅 참가비";

    private final PaymentRepository paymentRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final MemberRepository memberRepository;
    private final SubscriptionService subscriptionService;
    private final SubscriptionRepository subscriptionRepository;
    private final TossPaymentsClient tossPaymentsClient;
    private static final Set<PaymentStatus> HISTORY_STATUSES = Set.of(PaymentStatus.PAID, PaymentStatus.REFUNDED);
    private final HostService hostService;
    private final ParticipationService participationService;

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

        // 호스트 결제일 경우, 호스트 결제 가능 상태인지 확인
        if(plan.getPlanType() == PlanType.HOST) {
            hostService.validatePayable(memberId);
        }

        // 3. 주문 생성
        Member member = memberRepository.getReferenceById(memberId);
        Payment payment = Payment.forSubscription(member, plan, createOrderNo(SUBSCRIPTION_ORDER_PREFIX));
        paymentRepository.save(payment);

        return PaymentOrderResponseDto.from(payment);
    }

    @Transactional
    public PaymentOrderResponseDto createParticipationOrder(Long memberId, Long postId, String message) {
        // 신청 가능한지
        Participation participation = participationService.preparePaid(postId, memberId, message);

        // 주문 생성
        Member member = memberRepository.getReferenceById(memberId);
        Payment payment = Payment.forParticipation(
                member, participation.getId(), participation.getPost().getFee(),
                createOrderNo(PARTICIPATION_ORDER_PREFIX));
        paymentRepository.save(payment);

        return new PaymentOrderResponseDto(payment.getOrderNo(), PARTICIPATION_ORDER_NAME, payment.getAmount());
    }

    @Transactional
    public SubscriptionResponseDto confirmSubscription(Long memberId, PaymentConfirmRequestDto request) {
        // 필수값 확인
        if (request.paymentKey() == null || request.orderId() == null || request.amount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 정보가 올바르지 않습니다.");
        }
        // 1. 주문 조회, 동시 승인 방지
        Payment payment = paymentRepository.findWithLockByOrderNo(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."));

        // 2. 내 주문인지?
        if (!payment.isOwnedBy(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 주문만 결제할 수 있습니다.");
        }

        // 3. 이미 처리된 주문인지 (중복 방지)
        if (!payment.isReady()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리된 주문입니다.");
        }

        // 4. 금액 대조
        if (payment.getAmount() != request.amount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 금액이 일치하지 않습니다.");
        }

        // 5. 동시 승인 방지
        if (subscriptionService.hasActiveSubscription(memberId, payment.getPlan().getPlanType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 이용 중인 구독입니다.");
        }

        // 호스트 결제일 경우, 결제 가능 상태인지 확인
        if(payment.getPlan().getPlanType() == PlanType.HOST) {
            hostService.validatePayable(memberId);
        }

        // 6. 토스 승인 요청
        TossConfirmResponseDto toss = tossPaymentsClient.confirm(
                request.paymentKey(), payment.getOrderNo(), payment.getAmount());

        // 7. 금액 대조(토스)
        if (!TOSS_STATUS_DONE.equals(toss.status()) || toss.totalAmount() != payment.getAmount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 승인 결과가 올바르지 않습니다.");
        }

        // 8. 결제 완료 -> 구독 생성 -> 연결
        LocalDateTime now = LocalDateTime.now();
        payment.markPaid(toss.paymentKey(), toss.method(), now);
        Subscription subscription = new Subscription(payment.getMember(), payment.getPlan(), now);
        subscriptionRepository.save(subscription);
        payment.linkSubscription(subscription);

        if(payment.getPlan().getPlanType() == PlanType.HOST) {
            hostService.activateHost(memberId, subscription);
        }

        return SubscriptionResponseDto.from(subscription);
    }

    // 결제 PAID와 신청 APPLIED를 한 트랜잭션으로 묶음
    @Transactional
    public ParticipationResponseDto confirmParticipation(Long memberId, PaymentConfirmRequestDto request) {
        Payment payment = findConfirmablePayment(memberId, request, PaymentType.PARTICIPATION); // ① 주문 검사 (결제 행 잠금)
        Long participationId = payment.getParticipationId();

        participationService.validatePayable(participationId, memberId);

        TossConfirmResponseDto toss = requestTossConfirm(payment, request.paymentKey());

        payment.markPaid(toss.paymentKey(), toss.method(), LocalDateTime.now());
        return participationService.completePaid(participationId, memberId);
    }

    private Payment findConfirmablePayment(Long memberId, PaymentConfirmRequestDto request, PaymentType expectedType) {
        if (request.paymentKey() == null || request.orderId() == null || request.amount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 정보가 올바르지 않습니다.");
        }
        Payment payment = paymentRepository.findWithLockByOrderNo(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."));
        if (!payment.isOwnedBy(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 주문만 결제할 수 있습니다.");
        }
        if (payment.getPaymentType() != expectedType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 종류가 올바르지 않습니다.");
        }
        if (!payment.isReady()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리된 주문입니다.");
        }
        if (payment.getAmount() != request.amount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 금액이 일치하지 않습니다.");
        }
        return payment;
    }

    // 토스 승인 요청
    private TossConfirmResponseDto requestTossConfirm(Payment payment, String paymentKey) {
        TossConfirmResponseDto toss = tossPaymentsClient.confirm(
                paymentKey, payment.getOrderNo(), payment.getAmount());
        if (!TOSS_STATUS_DONE.equals(toss.status()) || toss.totalAmount() != payment.getAmount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "결제 승인 결과가 올바르지 않습니다.");
        }
        return toss;
    }

            // 주문 공통 검사

    // 내 결제내역
    public List<PaymentHistoryResponseDto> findMyPayments(Long memberId, PaymentType type) {
        List<Payment> payments = (type == null)
                ? paymentRepository.findAllByMember_IdAndStatusInOrderByCreatedAtDesc(memberId, HISTORY_STATUSES)
                : paymentRepository.findAllByMember_IdAndPaymentTypeAndStatusInOrderByCreatedAtDesc(memberId, type, HISTORY_STATUSES);

        return payments.stream()
                .map(PaymentHistoryResponseDto::from)
                .toList();
    }

    private String createOrderNo(String prefix)
    {
        return prefix + UUID.randomUUID().toString().replace("-", "");
    }
    private static final String TOSS_STATUS_DONE = "DONE";
}
