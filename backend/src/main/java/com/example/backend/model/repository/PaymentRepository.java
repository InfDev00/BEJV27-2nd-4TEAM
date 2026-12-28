package com.example.backend.model.repository;

import com.example.backend.model.entity.Payment;
import com.example.backend.model.enums.PaymentStatus;
import com.example.backend.model.enums.PaymentType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderNo(String orderNo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Payment> findWithLockByOrderNo(String orderNo);

    // 내 결제내역
    @EntityGraph(attributePaths = "plan")
    List<Payment> findAllByMember_IdAndStatusInOrderByCreatedAtDesc(
            Long memberId, Collection<PaymentStatus> statuses);

    // 내 결제 내역중 구독/참가비 구분
    @EntityGraph(attributePaths = "plan")
    List<Payment> findAllByMember_IdAndPaymentTypeAndStatusInOrderByCreatedAtDesc(
            Long memberId, PaymentType paymentType, Collection<PaymentStatus> statuses);

    // 결제 대기 또는 결제 완료 내역 존재 여부 확인
    boolean existsByParticipationIdInAndStatusIn(Collection<Long> participationIds,
            Collection<PaymentStatus> statuses);
}
