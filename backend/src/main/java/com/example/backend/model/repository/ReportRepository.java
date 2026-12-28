package com.example.backend.model.repository;

import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.ReportTargetType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;


public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("select r from Report r")
    Slice<Report> getAllReports(PageRequest request);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Report> findWithLockById(Long id);

    boolean existsByReporter_IdAndTargetTypeAndTargetId(Long reporterId, ReportTargetType targetType, String targetId);
}
