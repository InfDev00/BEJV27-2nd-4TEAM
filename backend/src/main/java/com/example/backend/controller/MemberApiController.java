package com.example.backend.controller;


import com.example.backend.model.dto.MemberEditDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MemberApiController {

    private final MemberService memberService;

    @Autowired
    public MemberApiController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/mypage/edit")
    public ResponseEntity<ApiResponse<Void>> editMember(@RequestBody MemberEditDto dto) {
        memberService.update(dto);
        return ResponseEntity.ok()
                .body(ApiResponse.success("회원정보가 정상적으로 수정되었습니다.", null));
    }
}
