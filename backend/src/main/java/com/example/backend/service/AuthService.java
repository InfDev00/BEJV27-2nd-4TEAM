package com.example.backend.service;


import com.example.backend.security.JwtAuthenticationFilter;
import com.example.backend.security.JwtProvider;
import com.example.backend.model.entity.Member;
import com.example.backend.model.dto.MemberLoginDto;
import com.example.backend.model.dto.MemberResponseDto;
import com.example.backend.model.dto.MemberSignupDto;
import com.example.backend.model.dto.TokenResult;
import com.example.backend.model.repository.MemberRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final String REFRESH_PREFIX = "RT:";

    private final PasswordEncoder passwordEncoder;
    private final MemberRepository memberRepository;
    private final JwtProvider jwtProvider;
    private final StringRedisTemplate redisTemplate;

    @Autowired
    public AuthService(PasswordEncoder passwordEncoder, MemberRepository memberRepository, JwtProvider jwtProvider, StringRedisTemplate redisTemplate) {
        this.passwordEncoder = passwordEncoder;
        this.memberRepository = memberRepository;
        this.jwtProvider = jwtProvider;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public void signup(MemberSignupDto dto) {

        if (memberRepository.existsByEmail(dto.getEmail())) {
            return;
        }

        if (memberRepository.existsByNickname(dto.getNickname())) {
            return;
        }

        if (memberRepository.existsByPhone(dto.getPhone())) {
            return;
        }

        LocalDate birth = dto.getBirthDate();
        if (birth == null) return;
        int age = Period.between(birth, LocalDate.now()).getYears();
        if (age < 19 || age >= 40) return;

        String password = passwordEncoder.encode(dto.getPassword());
        Member member = Member.create(dto.getEmail(), password, dto.getName(), dto.getNickname(),
                dto.getGender(), dto.getBirthDate(), dto.getPhone());

        memberRepository.save(member);
    }

    public TokenResult login(MemberLoginDto dto) {

        Member findMember = memberRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(dto.getPassword(), findMember.getPassword())) {
            throw new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        return issueTokens(findMember);
    }

    public TokenResult reissue(String refreshToken) {
        if (refreshToken == null) {
            return null; //throw new InvalidTokenException("로그인이 필요합니다.");
        }

        Long memberId;
        try {
            Claims claims = jwtProvider.parseClaims(refreshToken);
            memberId = Long.valueOf(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return null; //throw new InvalidTokenException("세션이 만료되었습니다. 다시 로그인해 주세요.");
        }


        String saved = redisTemplate.opsForValue().get(REFRESH_PREFIX + memberId);
        if (!refreshToken.equals(saved)) {
            return null; //throw new InvalidTokenException("세션이 만료되었습니다. 다시 로그인해 주세요.");
        }

        Member member = memberRepository.findById(memberId).orElse(null);
        //.orElseThrow(() -> new InvalidTokenException("존재하지 않는 회원입니다."));
        if (member == null) return null;

        return issueTokens(member);
    }

    public void logout(String accessToken, String refreshToken) {
        if (refreshToken != null && jwtProvider.isValid(refreshToken)) {
            String memberId = jwtProvider.parseClaims(refreshToken).getSubject();
            redisTemplate.delete(REFRESH_PREFIX + memberId);
        }

        if (accessToken != null && jwtProvider.isValid(accessToken)) {
            long remaining = jwtProvider.getRemainingMillis(accessToken);
            if (remaining > 0) {
                redisTemplate.opsForValue().set(JwtAuthenticationFilter.BLACKLIST_PREFIX + accessToken,
                        "logout", Duration.ofMillis(remaining));
            }
        }
    }

    public TokenResult issueTokens(Member member) {
        String accessToken = jwtProvider.createAccessToken(member);
        String refreshToken = jwtProvider.createRefreshToken(member);

        redisTemplate.opsForValue().set(REFRESH_PREFIX + member.getId(), refreshToken,
                Duration.ofMillis(jwtProvider.getRefreshExpirationMs()));

        return new TokenResult(accessToken, refreshToken, MemberResponseDto.from(member));
    }


}
