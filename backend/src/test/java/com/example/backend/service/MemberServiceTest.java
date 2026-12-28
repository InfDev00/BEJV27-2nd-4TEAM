package com.example.backend.service;

import com.example.backend.model.entity.Member;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.security.TokenManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.SliceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    private static final Long MEMBER_ID = 1L;

    @Mock
    private ParticipationService participationService;
    @Mock
    private ChatRoomService chatRoomService;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenManager tokenManager;
    @Mock
    private ProfileImageService profileImageService;
    @Mock
    private PostService postService;
    @Mock
    private PostLikeService postLikeService;
    @InjectMocks
    private MemberService memberService;

    private final Member member = Member.create("a@test.com", "encoded", "회원", "회원", "FEMALE",
                LocalDate.of(1999, 1, 1), "010-0000-0000");

    private void givenMember() {
        when(memberRepository.findWithLockById(MEMBER_ID)).thenReturn(Optional.of(member));
    }

    @Test
    void 탈퇴하면_회원의_모든_토큰을_차단한다() {
        givenMember();
        when(passwordEncoder.matches("pw", "encoded")).thenReturn(true);

        memberService.delete("pw", MEMBER_ID, "token");

        assertEquals(MemberStatus.DELETED, member.getStatus());
        verify(tokenManager).blacklistAccessToken("token");
        verify(tokenManager).deleteRefreshToken(MEMBER_ID);
        verify(tokenManager).blockMember(MEMBER_ID);
        verify(profileImageService).deleteAllByMember(MEMBER_ID);
        verify(postLikeService).deleteAllByMember(MEMBER_ID);
    }

    @Test
    void 비밀번호가_틀리면_탈퇴도_차단도_하지_않는다() {
        givenMember();
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> memberService.delete("wrong", MEMBER_ID, "token"));

        assertEquals(MemberStatus.ACTIVE, member.getStatus());
        verifyNoInteractions(tokenManager);
    }

    @Test
    void 검색어로_이메일과_닉네임을_찾는다() {
        when(memberRepository.findByEmailContainingOrNicknameContaining(eq("회원"), eq("회원"), any()))
                .thenReturn(new SliceImpl<>(List.of(member)));

        assertEquals("a@test.com", memberService.getMembers(0, 20, " 회원 ").getFirst().email());
        verify(memberRepository, never()).findAllMembers(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void 검색어가_없으면_전체를_조회한다(String keyword) {
        when(memberRepository.findAllMembers(any())).thenReturn(new SliceImpl<>(List.of(member)));

        assertEquals(1, memberService.getMembers(0, 20, keyword).size());
        verify(memberRepository, never()).findByEmailContainingOrNicknameContaining(any(), any(), any());
    }

    @Test
    void 확정_모임으로_탈퇴가_거절되면_회원_정보를_유지한다() {

        givenMember();

        when(passwordEncoder.matches("pw", "encoded"))
                .thenReturn(true);

        doThrow(new ResponseStatusException(
                HttpStatus.CONFLICT, "진행 예정인 확정 모임이 있습니다."
        )).when(postService).deleteAllByMember(MEMBER_ID);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> memberService.delete("pw", MEMBER_ID, "token"));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(MemberStatus.ACTIVE, member.getStatus());

        verifyNoInteractions(participationService, chatRoomService, profileImageService,
                tokenManager, postLikeService);
    }
}
