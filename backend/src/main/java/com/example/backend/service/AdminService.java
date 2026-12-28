package com.example.backend.service;


import com.example.backend.model.dto.RestrictionResponseDto;
import com.example.backend.model.entity.MemberRestriction;
import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.enums.RestrictionType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.MemberRestrictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReportService reportService;
    private final MemberRestrictionRepository memberRestrictionRepository;
    private final MemberRepository memberRepository;
    private final NotificationService notificationService;

    @Autowired
    public AdminService(ReportService reportService, MemberRestrictionRepository memberRestrictionRepository,
                        MemberRepository memberRepository, NotificationService notificationService) {
        this.reportService = reportService;
        this.memberRestrictionRepository = memberRestrictionRepository;
        this.memberRepository = memberRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void messageBlock(Long memberId, Long reportId, Integer days, String reason) {
        if (reportId == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제재할 신고를 선택해 주세요.");

        if (days == null || days < 1 || days > 30)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제재 일수는 1 ~ 30일 사이여야 합니다.");

        if (reason == null || reason.isBlank() || reason.length() > 300)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제재 사유는 1 ~ 300자여야 합니다.");

        Report report = reportService.updateStatus(reportId, memberId, ReportStatus.RESOLVED);

        if (memberRestrictionRepository.findFinalRestriction(LocalDateTime.now(), report.getReportedMember().getId(), RestrictionType.CHAT_RESTRICTION).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 채팅 제재 중인 회원입니다. 신고는 '처리 완료'로 마무리해 주세요.");

        MemberRestriction memberRestriction = MemberRestriction.builder()
                .member(report.getReportedMember())
                .restrictionType(RestrictionType.CHAT_RESTRICTION)
                .report(report)
                .admin(report.getHandler())
                .reason(reason)
                .startAt(LocalDateTime.now())
                .endAt(LocalDateTime.now().plusDays(days))
                .build();

        memberRestrictionRepository.save(memberRestriction);
        notificationService.notifyChatRestricted(report.getReportedMember(), days);
    }

    public List<RestrictionResponseDto> getRestrictions(int pageNumber, int pageSize) {
        if (pageNumber < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호는 0 이상이어야 합니다.");
        if (pageSize <= 0 || pageSize > MAX_PAGE_SIZE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 크기는 1 ~ 100 사이여야 합니다.");

        LocalDateTime now = LocalDateTime.now();
        return memberRestrictionRepository.findAllWithMember(PageRequest.of(pageNumber, pageSize)).getContent().stream()
                .map(restriction -> RestrictionResponseDto.from(restriction, now))
                .toList();
    }

    @Transactional
    public void liftRestriction(Long restrictionId, Long adminId) {
        memberRepository.findById(adminId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .filter(m -> m.getRole() == MemberRole.ADMIN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "관리자만 처리할 수 있습니다."));

        MemberRestriction restriction = memberRestrictionRepository.findWithLockById(restrictionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 제재가 존재하지 않습니다."));

        LocalDateTime now = LocalDateTime.now();
        if (!restriction.isActiveAt(now))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 끝난 제재입니다.");

        restriction.change(null, now.truncatedTo(ChronoUnit.SECONDS));
        notificationService.notifyChatRestrictionLifted(restriction.getMember());
    }
}
