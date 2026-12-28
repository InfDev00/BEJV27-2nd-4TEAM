package com.example.backend.service;


import com.example.backend.exception.DuplicateMemberException;
import com.example.backend.model.dto.member.MemberEditDto;
import com.example.backend.model.dto.member.MemberResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.security.TokenManager;
import com.example.backend.security.TokenResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ParticipationService participationService;
    private final ChatRoomService chatRoomService;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenManager tokenManager;
    private final ProfileImageService profileImageService;
    private final PostService postService;
    private final PostLikeService postLikeService;

    public MemberService(ParticipationService participationService,
                         ChatRoomService chatRoomService,
                         MemberRepository memberRepository, PasswordEncoder passwordEncoder, TokenManager tokenManager,
                         ProfileImageService profileImageService, PostService postService,
                         PostLikeService postLikeService) {
        this.participationService = participationService;
        this.chatRoomService = chatRoomService;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenManager = tokenManager;
        this.profileImageService = profileImageService;
        this.postService = postService;
        this.postLikeService = postLikeService;
    }

    public MemberResponseDto getMemberById(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."));
        if (member.getStatus() != MemberStatus.ACTIVE)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이미 탈퇴한 회원입니다.");
        return MemberResponseDto.from(member);
    }

    public List<MemberResponseDto> getMembers(int pageNumber, int pageSize, String keyword) {

        if (pageNumber < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 번호는 0보다 커야합니다.");
        }

        if (pageSize <= 0 || pageSize > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지 사이즈 크기의 범위는 1~100 사이여야 합니다.");
        }

        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by("name").ascending().and(Sort.by("id").ascending()));
        String trimmed = keyword == null ? "" : keyword.trim();
        Slice<Member> page = trimmed.isEmpty()
                ? memberRepository.findAllMembers(pageRequest)
                : memberRepository.findByEmailContainingOrNicknameContaining(trimmed, trimmed, pageRequest);
        List<Member> members = page.getContent();

        return members.stream()
                .map(member -> MemberResponseDto.from(member))
                .toList();
    }

    @Transactional
    public TokenResult update(MemberEditDto dto, Long memberId) {
        String nickname = null;
        String password = null;
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."));

        if (member.getStatus() != MemberStatus.ACTIVE)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이미 탈퇴한 회원입니다.");

        if (!StringUtils.hasText(dto.getCurrentPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "현재 비밀번호를 입력해주세요.");

        if (!passwordEncoder.matches(dto.getCurrentPassword(), member.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "입력하신 비밀번호가 일치하지 않습니다.");

        if (StringUtils.hasText(dto.getNickname()) && !dto.getNickname().equals(member.getNickname())) {
            if (memberRepository.existsByNickname(dto.getNickname()))
                throw new DuplicateMemberException("이미 사용하는 닉네임입니다.");
            nickname = dto.getNickname();
        }

        if (StringUtils.hasText(dto.getPassword())) {
            if (passwordEncoder.matches(dto.getPassword(), member.getPassword()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "새로운 비밀번호를 입력해주세요.");
            password = passwordEncoder.encode(dto.getPassword());
        }

        member.change(nickname, password);

        return tokenManager.issueTokens(member);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void delete(String password, Long memberId, String accessToken) {
        Member member = memberRepository.findWithLockById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."));

        if (member.getStatus() != MemberStatus.ACTIVE)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "이미 탈퇴한 회원입니다.");

        if (!passwordEncoder.matches(password, member.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "입력하신 비밀번호가 일치하지 않습니다.");
        }

        postService.deleteAllByMember(memberId);
        postLikeService.deleteAllByMember(memberId);
        participationService.cancelAllByMember(memberId);
        chatRoomService.leaveAllByMemberId(memberId);
        profileImageService.deleteAllByMember(memberId);
        member.withdraw();
        tokenManager.blacklistAccessToken(accessToken);
        tokenManager.deleteRefreshToken(memberId);
        tokenManager.blockMember(memberId); // 다른 기기에서 발급받은 토큰까지 차단
    }

}
