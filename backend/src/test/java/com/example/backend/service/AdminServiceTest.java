package com.example.backend.service;

import com.example.backend.model.dto.RestrictionResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.MemberRestriction;
import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.enums.RestrictionType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.MemberRestrictionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    private static final Long REPORTED_ID = 2L;
    private static final Long ADMIN_ID = 3L;
    private static final Long REPORT_ID = 10L;
    private static final Long RESTRICTION_ID = 20L;

    @Mock
    private ReportService reportService;
    @Mock
    private MemberRestrictionRepository memberRestrictionRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private NotificationService notificationService;
    @InjectMocks
    private AdminService adminService;

    private static Member member(Long id) {
        Member member = Member.create(id + "@test.com", "pw", "회원" + id, "회원" + id, "FEMALE",
                LocalDate.of(1999, 1, 1), "0100000000" + id);
        ReflectionTestUtils.setField(member, "id", id);
        return member;
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        assertEquals(expected, assertThrows(ResponseStatusException.class, action::run).getStatusCode());
    }

    private Report stubResolved() {
        Report report = Report.builder().id(REPORT_ID).reportedMember(member(REPORTED_ID)).handler(member(ADMIN_ID)).build();
        when(reportService.updateStatus(REPORT_ID, ADMIN_ID, ReportStatus.RESOLVED)).thenReturn(report);
        return report;
    }

    @Test
    void 제재하면_신고를_처리_완료하고_기간만큼_채팅을_제한한다() {
        Report report = stubResolved();

        adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, "욕설");

        ArgumentCaptor<MemberRestriction> captor = ArgumentCaptor.forClass(MemberRestriction.class);
        verify(memberRestrictionRepository).save(captor.capture());
        MemberRestriction saved = captor.getValue();
        assertEquals(RestrictionType.CHAT_RESTRICTION, saved.getRestrictionType());
        assertSame(report, saved.getReport());
        assertSame(report.getReportedMember(), saved.getMember());
        assertSame(report.getHandler(), saved.getAdmin());
        assertEquals("욕설", saved.getReason());
        assertEquals(7, Duration.between(saved.getStartAt(), saved.getEndAt()).toDays());
        verify(notificationService).notifyChatRestricted(report.getReportedMember(), 7);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, 31})
    void 제재_일수가_1일에서_30일_사이가_아니면_400(Integer days) {
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, days, "욕설"));
        verifyNoInteractions(reportService, memberRestrictionRepository);
    }

    @Test
    void 신고나_사유가_없거나_사유가_300자를_넘으면_400() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.messageBlock(ADMIN_ID, null, 7, "욕설"));
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, null));
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, " "));
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, "가".repeat(301)));
        verifyNoInteractions(reportService, memberRestrictionRepository);
    }

    @Test
    void 이미_처리된_신고로는_제재할_수_없다() {
        when(reportService.updateStatus(REPORT_ID, ADMIN_ID, ReportStatus.RESOLVED))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리된 신고입니다."));

        assertStatus(HttpStatus.CONFLICT, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, "욕설"));
        verifyNoInteractions(memberRestrictionRepository);
    }

    @Test
    void 이미_제재_중인_회원은_다시_제재할_수_없다() {
        stubResolved();
        when(memberRestrictionRepository.findFinalRestriction(any(), eq(REPORTED_ID), eq(RestrictionType.CHAT_RESTRICTION)))
                .thenReturn(Optional.of(new MemberRestriction()));

        assertStatus(HttpStatus.CONFLICT, () -> adminService.messageBlock(ADMIN_ID, REPORT_ID, 7, "욕설"));
        verify(memberRestrictionRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    private static Member admin() {
        Member admin = member(ADMIN_ID);
        admin.updateRole(MemberRole.ADMIN);
        return admin;
    }

    private static MemberRestriction restriction(LocalDateTime endAt) {
        return MemberRestriction.builder().id(RESTRICTION_ID).member(member(REPORTED_ID))
                .startAt(LocalDateTime.now().minusDays(1)).endAt(endAt).build();
    }

    @Test
    void 해제하면_바로_종료되고_회원에게_알린다() {
        MemberRestriction restriction = restriction(LocalDateTime.now().plusDays(3));
        when(memberRepository.findById(ADMIN_ID)).thenReturn(Optional.of(admin()));
        when(memberRestrictionRepository.findWithLockById(RESTRICTION_ID)).thenReturn(Optional.of(restriction));

        adminService.liftRestriction(RESTRICTION_ID, ADMIN_ID);

        assertFalse(restriction.isActiveAt(LocalDateTime.now()));
        assertEquals(0, restriction.getEndAt().getNano());
        verify(notificationService).notifyChatRestrictionLifted(restriction.getMember());
    }

    @Test
    void 이미_끝났거나_없는_제재는_해제할_수_없다() {
        when(memberRepository.findById(ADMIN_ID)).thenReturn(Optional.of(admin()));
        when(memberRestrictionRepository.findWithLockById(RESTRICTION_ID))
                .thenReturn(Optional.of(restriction(LocalDateTime.now().minusHours(1))), Optional.empty());

        assertStatus(HttpStatus.CONFLICT, () -> adminService.liftRestriction(RESTRICTION_ID, ADMIN_ID));
        assertStatus(HttpStatus.NOT_FOUND, () -> adminService.liftRestriction(RESTRICTION_ID, ADMIN_ID));
        verifyNoInteractions(notificationService);
    }

    @Test
    void DB에서_활성_관리자가_아니면_해제할_수_없다() {
        Member withdrawnAdmin = admin();
        withdrawnAdmin.withdraw();
        when(memberRepository.findById(ADMIN_ID)).thenReturn(
                Optional.empty(), Optional.of(member(ADMIN_ID)), Optional.of(withdrawnAdmin));

        for (int i = 0; i < 3; i++) {
            assertStatus(HttpStatus.FORBIDDEN, () -> adminService.liftRestriction(RESTRICTION_ID, ADMIN_ID));
        }
        verifyNoInteractions(memberRestrictionRepository, notificationService);
    }

    @Test
    void 제재_내역에서_진행_중인_제재를_구분한다() {
        when(memberRestrictionRepository.findAllWithMember(PageRequest.of(0, 20))).thenReturn(new SliceImpl<>(List.of(
                restriction(LocalDateTime.now().plusDays(1)), restriction(LocalDateTime.now().minusDays(1)))));

        List<RestrictionResponseDto> result = adminService.getRestrictions(0, 20);

        assertTrue(result.get(0).active());
        assertFalse(result.get(1).active());
        assertEquals("회원2", result.get(0).nickname());
        assertNull(result.get(0).reportId());
    }

    @Test
    void 제재_내역의_페이지_범위가_잘못되면_400() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.getRestrictions(-1, 20));
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.getRestrictions(0, 0));
        assertStatus(HttpStatus.BAD_REQUEST, () -> adminService.getRestrictions(0, 101));
    }
}
