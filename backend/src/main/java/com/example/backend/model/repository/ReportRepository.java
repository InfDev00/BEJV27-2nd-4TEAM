package com.example.backend.model.repository;

import com.example.backend.model.entity.Report;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("select r from Report r")
    Slice<Report> getAllReports(PageRequest request);

    @Query("select r from Report r where r.reporter.id = :reporterId and r.reportedMember.id = :reportedMemberId")
    Optional<Report> getReportByReportAndReportedId(@Param(value = "reportedId") Long reporterId,@Param(value = "reportedMemberId") Long reportedId);
}
