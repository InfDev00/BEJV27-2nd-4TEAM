package com.example.backend.controller;


import com.example.backend.model.dto.member.MemberEditDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.security.CookieManager;
import com.example.backend.security.TokenResult;
import com.example.backend.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MemberApiController {

    private final MemberService memberService;
    private final CookieManager cookieManager;

    @Autowired
    public MemberApiController(MemberService memberService, CookieManager cookieManager) {
        this.memberService = memberService;
        this.cookieManager = cookieManager;
    }

    @PostMapping("/mypage/edit")
    public ResponseEntity<ApiResponse<Void>> editMember(@RequestBody MemberEditDto dto, @AuthenticationPrincipal Long memberId) {
        TokenResult result = memberService.update(dto, memberId);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieManager.accessCookie(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE, cookieManager.refreshCookie(result.refreshToken()).toString())
                .body(ApiResponse.success("회원정보가 정상적으로 수정되었습니다.", null));
    }
}
