package com.example.backend.controller;

import com.example.backend.model.dto.ParticipationRequestDto;
import com.example.backend.model.dto.ParticipationResponseDto;
import com.example.backend.model.entity.ParticipationStatus;
import com.example.backend.service.ParticipationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/post/{postId}/participation")
public class ParticipationController {

    private final ParticipationService service;

    @Autowired
    public ParticipationController (ParticipationService service) {
        this.service = service;
    }

    // 매칭 신청 : memberId 는 로그인한 회원의 id (예호님 JWT 필터가 넣어줌)
    @PostMapping
    public ResponseEntity<ParticipationResponseDto> apply (@PathVariable Long postId,
                                                           @AuthenticationPrincipal Long memberId,
                                                           @RequestBody ParticipationRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.apply(postId, memberId, request));
    }

    // 신청자 목록 : ?status=APPLIED 처럼 붙이면 그 상태만, 안 붙이면 전체
    @GetMapping
    public ResponseEntity<List<ParticipationResponseDto>> findApplicants(@PathVariable Long postId,
                                                                         @AuthenticationPrincipal Long memberId,
                                                                         @RequestParam(required = false)
                                                                         ParticipationStatus status) {
        return ResponseEntity.ok(service.findApplicants(postId, memberId, status));
    }
}
