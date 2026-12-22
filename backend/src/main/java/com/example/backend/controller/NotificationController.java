package com.example.backend.controller;

import com.example.backend.model.dto.NotificationDto;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @Autowired
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping(value = "/subscribe")
    public SseEmitter subscribe(@AuthenticationPrincipal Long memberId) {
        return notificationService.subscribe(memberId);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationDto>>> findUnread(@AuthenticationPrincipal Long memberId,
                                                                         @RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("안 읽은 알림 조회 성공",
                notificationService.findUnread(memberId, page, size)));
    }

    @PatchMapping("/read/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> readById(@PathVariable Long notificationId,
                                                      @AuthenticationPrincipal Long memberId) {
        notificationService.read(memberId, notificationId);
        return ResponseEntity.ok(ApiResponse.success("읽기 처리 성공", null));
    }

    @PatchMapping("/read")
    public ResponseEntity<ApiResponse<Void>> readAll(@AuthenticationPrincipal Long memberId) {
        notificationService.readAll(memberId);
        return ResponseEntity.ok(ApiResponse.success("전부 읽기 처리 성공", null));
    }
}
