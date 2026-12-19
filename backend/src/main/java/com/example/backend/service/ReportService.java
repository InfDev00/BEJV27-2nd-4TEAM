package com.example.backend.service;

import com.example.backend.model.dto.ReportResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReportRepository reportRepository;
    private final MemberRepository memberRepository;

    @Autowired
    public ReportService(ReportRepository reportRepository, MemberRepository memberRepository) {
        this.reportRepository = reportRepository;
        this.memberRepository = memberRepository;
    }

    public List<ReportResponseDto> getReports(int pageNumber, int pageSize) {

        if (pageNumber < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호는 0보다 커야합니다.");
        }

        if (pageSize <= 0 || pageSize > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 사이즈 크기의 범위는 1~100 사이여야 합니다.");
        }

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());

        Slice<Report> reports = reportRepository.getAllReports(pageRequest);

        return reports.getContent().stream()
                .map(report -> ReportResponseDto.from(report))
                .toList();
    }

    public ReportResponseDto findById(Long id) {
        Report report = reportRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "찾는 신고가 존재하지 않습니다."));

        return ReportResponseDto.from(report);
    }

    @Transactional
    public void updateStatus(Long reportId, Long adminId, ReportStatus status) {
        Report report = reportRepository.findById(reportId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "찾는 신고가 존재하지 않습니다."));
        Member admin = memberRepository.getReferenceById(adminId);
        report.change(admin, status);
    }
}
