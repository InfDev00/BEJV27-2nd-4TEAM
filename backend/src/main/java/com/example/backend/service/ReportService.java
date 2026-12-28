package com.example.backend.service;

import com.example.backend.model.dto.ReportDto;
import com.example.backend.model.dto.ReportResponseDto;
import com.example.backend.model.entity.*;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.enums.ReportTargetType;
import com.example.backend.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReportRepository reportRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final ProfileRepository profileRepository;
    private final BlockService blockService;
    private final NotificationService notificationService;

    @Autowired
    public ReportService(ReportRepository reportRepository, MemberRepository memberRepository, CommentRepository commentRepository, PostRepository postRepository, ProfileRepository profileRepository, BlockService blockService, NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.memberRepository = memberRepository;
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.profileRepository = profileRepository;
        this.blockService = blockService;
        this.notificationService = notificationService;
    }

    // 신고 저장 기능
    @Transactional
    public void save(ReportDto dto, Long userId) {

        if (dto.targetType() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "타겟 타입의 정보를 받지 못했습니다.");
        if (!StringUtils.hasText(dto.targetId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "타겟 Id 값을 받지 못했습니다.");
        if (!StringUtils.hasText(dto.reason()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 사유를 입력해주세요.");

        if (dto.reason().length() > 30)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 사유는 30자까지만 가능합니다.");
        if (dto.detail() != null && dto.detail().length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "상세 내용은 1000자까지만 가능합니다.");

        Long targetId = parseTargetId(dto.targetId());

        Member reportedMember = findReportedMemberByRequest(dto.targetType(), targetId);
        if (reportedMember == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 접수에 실패하였습니다.");

        if (reportedMember.getId().equals(userId))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "본인은 신고할 수 없습니다.");

        if (reportRepository.existsByReporter_IdAndTargetTypeAndTargetId(userId, dto.targetType(), String.valueOf(targetId)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신고한 대상입니다.");


        Report report = Report.builder()
                .reporter(memberRepository.getReferenceById(userId))
                .reportedMember(reportedMember)
                .detail(dto.detail())
                .reason(dto.reason())
                .targetId(String.valueOf(targetId))
                .targetType(dto.targetType())
                .build();
        try {
            reportRepository.save(report);
            // 동시 요청으로 UNIQUE 제약에 걸린 경우
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신고한 대상입니다.");
        }

        // 신고한 회원은 자동으로 차단한다
        blockService.blockByReport(userId, reportedMember);
    }

    // 신고 목록을 페이징하여 가져온다.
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

    // 신고 처리 상태를 업데이트
    @Transactional
    public Report updateStatus(Long reportId, Long adminId, ReportStatus status) {
        if (status != ReportStatus.RESOLVED && status != ReportStatus.REJECTED)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고는 처리 완료 또는 반려로만 변경할 수 있습니다.");

        Member admin = memberRepository.findById(adminId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .filter(m -> m.getRole() == MemberRole.ADMIN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "관리자만 처리할 수 있습니다."));

        Report report = reportRepository.findWithLockById(reportId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "찾는 신고가 존재하지 않습니다."));
        if (report.getStatus() != ReportStatus.RECEIVED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리된 신고입니다.");

        report.change(admin, status);
        notificationService.notifyReportResult(report);
        return report;
    }

    // 신고한 대상 타입에 따라 신고당한 회원의 정보를 가져온다.
    private Member findReportedMemberByRequest(ReportTargetType targetType, Long targetId) {
        switch (targetType) {
            case ReportTargetType.COMMENT -> {
                Comment comment = commentRepository.findById(targetId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 댓글이 존재하지 않습니다."));
                // 삭제된 댓글인지 까지 확인
                if (comment.getDeletedAt() != null)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이미 삭제된 댓글입니다.");
                return comment.getMember();
            }
            case ReportTargetType.POST -> {
                // 삭제된 게시글인지 까지 확인
                Post post = postRepository.findByIdAndDeletedAtIsNull(targetId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글이 존재하지 않습니다."));
                return post.getMember();
            }
            case ReportTargetType.PROFILE -> {
                // PROFILE의 targetId는 프로필 ID가 아니라 회원 ID
                Profile profile = profileRepository.findByMember_Id(targetId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 프로필이 존재하지 않습니다."));
                return profile.getMember();
            }
        }
        return null;
    }

    // targetId에서 정수를 추출해 반환하며 잘못된 문자열 값일경우 예외 발생
    private Long parseTargetId(String targetId) {
        try {
            return Long.valueOf(targetId);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 대상 ID가 올바르지 않습니다.");
        }
    }
}
