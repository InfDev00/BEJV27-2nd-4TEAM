package com.example.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// 게시글·프로필 화면. 데이터는 각 화면 JS가 /api/** 로 가져오고, 여기선 경로 값과 로그인 정보만 넘긴다.
@Controller
public class PageController {

    // 비회원도 볼 수 있다 (SecurityConfig 에서 GET /posts/* 허용)
    @GetMapping("/posts/{postId}")
    public String postDetail(@PathVariable Long postId, @AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("postId", postId);
        model.addAttribute("loggedIn", memberId != null);
        model.addAttribute("myId", memberId);
        return "post-detail";
    }

    // /posts/new 도 GET /posts/* 허용에 걸리므로 여기서 로그인을 확인한다.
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
        return "applicants";
    }

    @GetMapping("/profiles/{memberId}")
    public String profile(@PathVariable Long memberId, @AuthenticationPrincipal Long myId, Model model) {
        if (memberId.equals(myId)) return "redirect:/mypage";
        model.addAttribute("memberId", memberId);
        return "profile";
    }
}
