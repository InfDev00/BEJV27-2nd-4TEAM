package com.example.backend.service;

import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Notification;
import com.example.backend.model.entity.Report;
import com.example.backend.model.enums.NotificationType;
import com.example.backend.model.enums.ReportStatus;
import com.example.backend.model.repository.BlockRepository;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.NotificationRepository;
import com.example.backend.model.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private PostRepository postRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private BlockRepository blockRepository;
    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        when(notificationRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private static Member member(Long id) {
        Member member = Member.create(id + "@test.com", "pw", "회원" + id, "회원" + id, "FEMALE",
                LocalDate.of(1999, 1, 1), "0100000000" + id);
        ReflectionTestUtils.setField(member, "id", id);
        return member;
    }

    private void assertSystemNotification(Member receiver, String expected) {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();
        assertSame(receiver, saved.getReceiver());
        assertNull(saved.getSender());
        assertNull(saved.getTargetType());
        assertNull(saved.getTargetId());
        assertEquals(NotificationType.SYSTEM, saved.getNotificationType());
        assertTrue(saved.getContent().contains(expected));
    }

    @ParameterizedTest
    @CsvSource({"RESOLVED,조치했습니다", "REJECTED,반려되었습니다"})
    void 신고_결과는_처리한_관리자를_숨기고_신고자에게_알린다(ReportStatus status, String expected) {
        Member reporter = member(1L);

        notificationService.notifyReportResult(Report.builder()
                .reporter(reporter).reportedMember(member(2L)).handler(member(3L)).status(status).build());

        assertSystemNotification(reporter, expected);
    }

    @Test
    void 채팅_제한_기간을_알린다() {
        Member member = member(2L);
        notificationService.notifyChatRestricted(member, 7);
        assertSystemNotification(member, "7일간 채팅 메시지 전송이 제한");
    }

    @Test
    void 채팅_제한_해제를_알린다() {
        Member member = member(2L);
        notificationService.notifyChatRestrictionLifted(member);
        assertSystemNotification(member, "해제되었습니다");
    }
}
