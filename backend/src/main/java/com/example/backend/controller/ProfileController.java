package com.example.backend.controller;

import com.example.backend.model.dto.ApiResponse;
import com.example.backend.model.dto.ProfileRequest;
import com.example.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor

public class ProfileController {

    private final ProfileService profileService;

    // POST -> 프로필 등록
    @PostMapping
    public ResponseEntity<ApiResponse<Long>> create(
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestBody ProfileRequest request
    ) {
        Long profileId = profileService.create(memberId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("프로필 등록 성공", profileId));
    }
}
