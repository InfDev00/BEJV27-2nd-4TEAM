package com.example.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberController {

    // 액세스 토큰이 HttpOnly 쿠키라 로그인 여부는 서버에서 넘긴다.
    @GetMapping("/")
    public String home(@AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("loggedIn", memberId != null);
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @GetMapping("/mypage")
    public String myPage() {return "mypage";}

    @GetMapping("/mypage/edit")
    public String editMember() {return "edit-member";}

    @GetMapping("/mypage/user_delete")
    public String userDelete() {return "user-delete";}
}
