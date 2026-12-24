package com.example.backend.controller;

import com.example.backend.model.dto.MemberRestrictionDto;
import com.example.backend.model.dto.member.MemberResponseDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.AdminService;
import com.example.backend.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final MemberService memberService;
    private final AdminService adminService;

    @Autowired
    public AdminApiController(MemberService memberService, AdminService adminService) {
        this.memberService = memberService;
        this.adminService = adminService;
    }

    @GetMapping("/members")
    public ResponseEntity<ApiResponse<List<MemberResponseDto>>> getMembers(@RequestParam(name = "pageNumber") Integer pageNumber,
                                                                           @RequestParam(name = "pageSize") Integer pageSize) {
        List<MemberResponseDto> members = memberService.getMembers(pageNumber, pageSize);
        return ResponseEntity.ok()
                .body(ApiResponse.success("회원 정보를 가져오는데 성공하였습니다.", members));
    }

    @PostMapping("/reports")
    public ResponseEntity<ApiResponse<Void>> messageBlock(@RequestBody MemberRestrictionDto dto,
                                                          @AuthenticationPrincipal Long userId) {
        adminService.messageBlock(userId, dto.reportId(), dto.days(), dto.reason());
        return ResponseEntity.ok()
                .body(ApiResponse.success("제제가 성공적으로 처리되었습니다.", null));
    }

}
