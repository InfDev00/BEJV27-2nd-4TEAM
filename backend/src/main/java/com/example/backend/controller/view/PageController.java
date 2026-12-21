package com.example.backend.controller.view;

import com.example.backend.service.MemberService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Controller
public class PageController {

    private final MemberService memberService;

    public PageController(MemberService memberService) {
        this.memberService = memberService;
    }

    // ── 임시 데이터 ─────────────────────────────────────────────────────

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

    @GetMapping("/profiles/{memberId}")
    public String profile(@PathVariable Long memberId, @AuthenticationPrincipal Long myId, Model model) {
        if (memberId.equals(myId)) return "redirect:/mypage";
        model.addAttribute("memberId", memberId);
        LocalDate birthDate = memberService.getMemberById(memberId).birthDate();
        model.addAttribute("age", Period.between(birthDate, LocalDate.now()).getYears());
        return "profile";
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("loggedIn", memberId != null);
        return "index";
    }
}
