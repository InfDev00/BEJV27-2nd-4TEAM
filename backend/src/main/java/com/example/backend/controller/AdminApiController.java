package com.example.backend.controller;

import com.example.backend.model.dto.MemberRestrictionDto;
import com.example.backend.model.dto.RestrictionResponseDto;
import com.example.backend.model.dto.member.MemberResponseDto;
import com.example.backend.model.dto.verification.VerificationResponseDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.AdminService;
import com.example.backend.service.HostService;
import com.example.backend.service.MemberService;
import com.example.backend.service.VerificationService;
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
    private final VerificationService verificationService;
    private final HostService hostService;

    @Autowired
    public AdminApiController(MemberService memberService,
                              AdminService adminService,
                              VerificationService verificationService,
                              HostService hostService) {
        this.memberService = memberService;
        this.adminService = adminService;
        this.verificationService = verificationService;
        this.hostService = hostService;
    }

    @GetMapping("/members")
    public ResponseEntity<ApiResponse<List<MemberResponseDto>>> getMembers(@RequestParam(name = "pageNumber") Integer pageNumber,
                                                                           @RequestParam(name = "pageSize") Integer pageSize,
                                                                           @RequestParam(name = "keyword", required = false) String keyword) {
        List<MemberResponseDto> members = memberService.getMembers(pageNumber, pageSize, keyword);
        return ResponseEntity.ok()
                .body(ApiResponse.success("회원 정보를 가져오는데 성공하였습니다.", members));
    }

    // 주선자 검증 화면 : 신청한 회원의 휴대폰/동네 인증 결과
    @GetMapping("/members/{memberId}/verifications")
    public ResponseEntity<ApiResponse<List<VerificationResponseDto>>> getVerifications(@PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.success("인증 결과를 가져오는데 성공하였습니다.",
                verificationService.findHostVerifications(memberId)));
    }

    @PostMapping("/reports")
    public ResponseEntity<ApiResponse<Void>> messageBlock(@RequestBody MemberRestrictionDto dto,
                                                          @AuthenticationPrincipal Long userId) {
        adminService.messageBlock(userId, dto.reportId(), dto.days(), dto.reason());
        return ResponseEntity.ok()
                .body(ApiResponse.success("제재가 성공적으로 처리되었습니다.", null));
    }

    @GetMapping("/restrictions")
    public ResponseEntity<ApiResponse<List<RestrictionResponseDto>>> getRestrictions(@RequestParam(name = "pageNumber") Integer pageNumber,
                                                                                     @RequestParam(name = "pageSize") Integer pageSize) {
        return ResponseEntity.ok()
                .body(ApiResponse.success("제재 내역을 성공적으로 불러왔습니다.", adminService.getRestrictions(pageNumber, pageSize)));
    }

    @PatchMapping("/restrictions/{id}/lift")
    public ResponseEntity<ApiResponse<Void>> liftRestriction(@PathVariable(name = "id") Long restrictionId,
                                                             @AuthenticationPrincipal Long adminId) {
        adminService.liftRestriction(restrictionId, adminId);
        return ResponseEntity.ok()
                .body(ApiResponse.success("제재를 해제했습니다.", null));
    }

}
