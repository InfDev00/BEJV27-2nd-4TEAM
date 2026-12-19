package com.example.backend.service;

import com.example.backend.model.dto.ReportDto;
import com.example.backend.model.dto.ReportResponseDto;
import com.example.backend.model.entity.*;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.enums.ReportTargetType;
import com.example.backend.model.repository.*;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    public ReportService(ReportRepository reportRepository, MemberRepository memberRepository, CommentRepository commentRepository, PostRepository postRepository, ProfileRepository profileRepository) {
        this.reportRepository = reportRepository;
        this.memberRepository = memberRepository;
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public void save(ReportDto dto, Long id) {

        if (dto.targetType() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "타겟 타입의 정보를 받지 못했습니다.");
        if (!StringUtils.hasText(dto.targetId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "타겟 Id 값을 받지 못했습니다.");
        if (!StringUtils.hasText(dto.reason()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 사유를 입력해주세요");

        Member reportedMember = findReportedMemberByRequest(dto);
        if (reportedMember == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신고 접수에 실패하였습니다.");

        Report findReport = reportRepository.findById()

        Report report = Report.builder()
                .reporter(memberRepository.getReferenceById(id))
                .reportedMember(reportedMember)
                .detail(dto.detail())
                .reason(dto.reason())
                .targetId(dto.targetId())
                .targetType(dto.targetType())
                .build();
        reportRepository.save(report);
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

    private Member findReportedMemberByRequest(ReportDto dto) {
        switch (dto.targetType()) {
            case ReportTargetType.COMMENT -> {
                Comment comment = commentRepository.findById(Long.valueOf(dto.targetId())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 댓글이 존재하지 않습니다."));
                return comment.getMember();
            }
            case ReportTargetType.POST -> {
                Post post = postRepository.findById(Long.valueOf(dto.targetId())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글이 존재하지 않습니다."));
                return post.getMember();
            }
            case ReportTargetType.PROFILE -> {
                Profile profile = profileRepository.findById(Long.valueOf(dto.targetId())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 프로필이 존재하지 않습니다."));
                return profile.getMember();
            }
        }
        return null;
    }
}
