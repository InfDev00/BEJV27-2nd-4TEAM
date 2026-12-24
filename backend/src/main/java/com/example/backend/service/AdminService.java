package com.example.backend.service;


import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.MemberRestriction;
import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.RestrictionType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.MemberRestrictionRepository;
import com.example.backend.model.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final MemberRepository memberRepository;
    private final ReportRepository reportRepository;
    private final MemberRestrictionRepository memberRestrictionRepository;

    @Autowired
    public AdminService(MemberRepository memberRepository, ReportRepository reportRepository, MemberRestrictionRepository memberRestrictionRepository) {
        this.memberRepository = memberRepository;
        this.reportRepository = reportRepository;
        this.memberRestrictionRepository = memberRestrictionRepository;
    }

    @Transactional
    public void messageBlock(Long memberId, Long reportId, Integer days, String reason) {
        Member admin = memberRepository.findById(memberId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원가입이 필요합니다."));

        Report report = reportRepository.findById(reportId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 신고가 존재하지 않습니다."));

        if (days == null || days < 1 || days > 30)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제재 일수는 1 ~ 30일 사이여야 합니다.");

        if (reason == null || reason.isBlank() || reason.length() > 300)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제재 사유는 1 ~ 300자여야 합니다.");

        if (memberRestrictionRepository.findFinalRestriction(LocalDateTime.now(), report.getReportedMember().getId(), RestrictionType.CHAT_RESTRICTION).isPresent())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 제제된 회원입니다.");

        MemberRestriction memberRestriction = MemberRestriction.builder()
                .member(report.getReportedMember())
                .restrictionType(RestrictionType.CHAT_RESTRICTION)
                .report(report)
                .admin(admin)
                .reason(reason)
                .startAt(LocalDateTime.now())
                .endAt(LocalDateTime.now().plusDays(days))
                .build();

        memberRestrictionRepository.save(memberRestriction);
    }
}
