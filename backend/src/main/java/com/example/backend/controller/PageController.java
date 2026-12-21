package com.example.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 화면(Thymeleaf) 주소 연결. 데이터는 각 화면 JS가 /api/** 로 가져온다.
// API가 아직 없는 값은 아래 TEMP_ 임시 데이터로 채운다 — 해당 API가 생기면 화면이 그 API를 쓰도록 바꾸고 임시 데이터는 지운다.
// (필요한 API 목록: "화면 구현을 위해 필요한 백엔드 기능 정리" 문서)
@Controller
public class PageController {

    // ── 임시 데이터 ─────────────────────────────────────────────────────

    private static final int TEMP_AGE = 29;
    private static final String TEMP_EMAIL = "user@example.com";
    private static final String TEMP_HOST_GENDER = "MALE";
    private static final List<Map<String, Object>> TEMP_ROOMS = List.of(
            room(5L, "DIRECT", "여자1", 7L, null, 2, "다음에 같이 뛰어요 :)", "2026-12-21T16:39:00", 1),
            room(7L, "DIRECT", "여자3", 9L, null, 2, "이번 주말에 같이 보실래요?", "2026-12-21T16:34:00", 3),
            room(1L, "GROUP", "마감된 모임 (단체 채팅방 있음)", null, 5L, 3, "넵 알겠습니다", "2026-12-21T16:14:00", 2),
            room(6L, "DIRECT", "여자2", 8L, null, 2, "좋아요, 다음에 같이 이야기해요", "2026-12-20T17:09:00", 0)
    );

    private static Map<String, Object> room(Long roomId, String type, String title, Long partnerId, Long postId,
                                            int memberCount, String lastContent, String lastAt, int unread) {
        Map<String, Object> m = new HashMap<>();
        m.put("roomId", roomId);
        m.put("type", type);
        m.put("title", title);
        m.put("partnerId", partnerId);
        m.put("postId", postId);
        m.put("memberCount", memberCount);
        m.put("lastContent", lastContent);
        m.put("lastAt", lastAt);
        m.put("unread", unread);
        return m;
    }

    // ── 화면 ────────────────────────────────────────────────────────────

    @GetMapping("/chats")
    public String chats(@AuthenticationPrincipal Long memberId,
                        @RequestParam(required = false) Long room,
                        Model model) {
        model.addAttribute("rooms", TEMP_ROOMS);
        model.addAttribute("myId", memberId);
        model.addAttribute("initialRoom", room);
        return "chats";
    }

    @GetMapping("/posts/{postId}")
    public String postDetail(@PathVariable Long postId, @AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("postId", postId);
        model.addAttribute("loggedIn", memberId != null);
        model.addAttribute("myId", memberId);
        return "post-detail";
    }

    @GetMapping("/posts/new")
    public String newPost(@AuthenticationPrincipal Long memberId, Model model) {
        if (memberId == null) return "redirect:/login?redirect=/posts/new";
        model.addAttribute("postId", null);
        return "post-form";
    }

    @GetMapping("/posts/{postId}/edit")
    public String editPost(@PathVariable Long postId, Model model) {
        model.addAttribute("postId", postId);
        return "post-form";
    }

    @GetMapping("/posts/{postId}/applicants")
    public String applicants(@PathVariable Long postId, Model model) {
        model.addAttribute("postId", postId);
        model.addAttribute("applicantMeta", Map.of());   // TODO: 신청자별 { gender, age, interests } — API 생기면 제거
        model.addAttribute("hostGender", TEMP_HOST_GENDER);
        return "applicants";
    }

    @GetMapping("/profiles/{memberId}")
    public String profile(@PathVariable Long memberId, @AuthenticationPrincipal Long myId, Model model) {
        if (memberId.equals(myId)) return "redirect:/mypage";
        model.addAttribute("memberId", memberId);
        model.addAttribute("age", TEMP_AGE);
        return "profile";
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("loggedIn", memberId != null);
        return "index";
    }

    // MemberController에서 이동 필요 (로그인 필요 — SecurityConfig)
//    @GetMapping("/mypage")
//    public String myPage(Model model) {
//        model.addAttribute("age", TEMP_AGE);
//        return "mypage";
//    }

    @GetMapping("/mypage/edit")
    public String editMember(Model model) {
        model.addAttribute("email", TEMP_EMAIL);
        return "edit-member";
    }
}
