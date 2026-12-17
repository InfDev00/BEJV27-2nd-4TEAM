package com.example.backend.service;


import com.example.backend.exception.DuplicateMemberException;
import com.example.backend.model.dto.MemberEditDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.security.TokenResult;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder, AuthService authService) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    @Transactional
    public TokenResult update(MemberEditDto dto, Long memberId, String refreshToken) {
        String nickname = null;
        String password = null;
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."));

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

        return authService.reissue(refreshToken);
    }

}
