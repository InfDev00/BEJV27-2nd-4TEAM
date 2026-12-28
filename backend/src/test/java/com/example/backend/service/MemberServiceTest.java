package com.example.backend.service;

import com.example.backend.model.entity.Member;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.security.TokenManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    @InjectMocks
    private MemberService memberService;

    private final Member member = Member.create("a@test.com", "encoded", "회원", "회원", "FEMALE",
                LocalDate.of(1999, 1, 1), "010-0000-0000");

    private void givenMember() {
        when(memberRepository.findById(MEMBER_ID)).thenReturn(Optional.of(member));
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
    }

    @Test
    void 비밀번호가_틀리면_탈퇴도_차단도_하지_않는다() {
        givenMember();
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> memberService.delete("wrong", MEMBER_ID, "token"));

        assertEquals(MemberStatus.ACTIVE, member.getStatus());
        verifyNoInteractions(tokenManager);
    }
}
