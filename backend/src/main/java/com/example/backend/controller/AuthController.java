package com.example.backend.controller;


import com.example.backend.model.dto.member.MemberLoginDto;
import com.example.backend.model.dto.member.MemberSignupDto;
import com.example.backend.security.*;
import com.example.backend.model.dto.*;
import com.example.backend.service.AuthService;
import com.example.backend.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String ACCESS_COOKIE = "accessToken";
    private static final String REFRESH_COOKIE = "refreshToken";

    private final AuthService authService;
    private final JwtProvider jwtProvider;
    private final MemberService memberService;

    @Autowired
    public AuthController(AuthService authService, JwtProvider jwtProvider, MemberService memberService) {
        this.authService = authService;
        this.jwtProvider = jwtProvider;
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@RequestBody MemberSignupDto dto) {
        authService.signup(dto);
        return ResponseEntity.ok()
                .body(ApiResponse.success("회원가입 성공", null));
    }

    // 로그인 시 jwt 토큰을 쿠키에 저장하도록 설정한다.
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(@RequestBody MemberLoginDto dto) {
        TokenResult result = authService.login(dto);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(ApiResponse.success("로그인 성공", null));
    }

    // Access Token이 만료되어 인증을 받지 못했다면 재발급을 받기 위해서 클라이언트는 해당 요청을 호출한다.
    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<Void>> reissue(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        TokenResult result = authService.reissue(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(ApiResponse.success("토큰 재발급 성공", null));
    }

    // 로그아웃 시 브라우저에 jwt 토큰 쿠키값을 지워줘서 로그인 시 새로 인증을 받아야만 서비스를 이용할 수 있게한다.
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@CookieValue(name = ACCESS_COOKIE, required = false) String accessToken,
                                                    @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        authService.logout(accessToken, refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie(ACCESS_COOKIE, "/").toString())
                .header(HttpHeaders.SET_COOKIE, expiredCookie(REFRESH_COOKIE, "/api/auth").toString())
                .body(ApiResponse.success("로그아웃 성공", null));
    }

    @PostMapping("/mypage/edit")
    public ResponseEntity<ApiResponse<Void>> editMember(@RequestBody MemberEditDto dto, @AuthenticationPrincipal Long memberId,
                                                        @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        TokenResult result = memberService.update(dto, memberId, refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(ApiResponse.success("회원정보가 정상적으로 수정되었습니다.", null));
    }

    private ResponseCookie accessCookie(String accessToken) {
        return ResponseCookie.from(ACCESS_COOKIE, accessToken)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(jwtProvider.getAccessExpirationMs()))
                .build();
    }

    private ResponseCookie refreshCookie(String refreshToken) {
        return ResponseCookie.from(REFRESH_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofMillis(jwtProvider.getRefreshExpirationMs()))
                .build();
    }

    // 로그아웃 혹은 쿠키의 삭제처리가 필요할 때 호출하여 해당 쿠키를 만료시킨다.
    private ResponseCookie expiredCookie(String name, String path) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path(path)
                .maxAge(0)
                .build();
    }
}
