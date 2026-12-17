package com.example.backend.controller;

import com.example.backend.security.ApiResponse;
import com.example.backend.model.dto.ProfileRequest;
import com.example.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.example.backend.model.dto.ProfileResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor

public class ProfileController {

    private final ProfileService profileService;

    // POST -> 프로필 등록
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> create(
            @AuthenticationPrincipal Long memberId,
            @RequestBody ProfileRequest request
    ) {
        Long profileId = profileService.create(memberId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("프로필 등록 성공", profileId));
    }

    @GetMapping("/me")
    public ApiResponse<ProfileResponse> findMine(
            @AuthenticationPrincipal Long memberId
    ) {
        return ApiResponse.success("내 프로필 조회 성공", profileService.findByMemberId(memberId));
    }

    @GetMapping("/{memberId}")
    public ApiResponse<ProfileResponse> findByMemberId(
            @PathVariable Long memberId
    ) {
        return ApiResponse.success("프로필 조회 성공", profileService.findByMemberId(memberId));
    }
}
