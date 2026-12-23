package com.example.backend.controller.view;

import com.example.backend.service.MemberService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.Period;

@Controller
public class MemberController {

    private final MemberService memberService;
    private final String tossClientKey;

    public MemberController(MemberService memberService,
                            @Value("${toss.payments.client-key:}") String tossClientKey) {
        this.memberService = memberService;
        this.tossClientKey = tossClientKey;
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
    public String myPage(@AuthenticationPrincipal Long memberId, Model model) {
        if (memberId == null) return "redirect:/login?redirect=/mypage";
        LocalDate birthDate = memberService.getMemberById(memberId).birthDate();
        model.addAttribute("age", Period.between(birthDate, LocalDate.now()).getYears());
        return "mypage";
    }

    @GetMapping("/mypage/activity")
    public String activity(@AuthenticationPrincipal Long memberId, Model model) {
        model.addAttribute("myId", memberId);
        return "activity";
    }

    // 정기 결제 상품 선택. 토스 결제창에서 돌아오는 주소로도 쓴다 (?paymentKey=... / ?code=...)
    @GetMapping("/mypage/subscription")
    public String subscription(Model model) {
        model.addAttribute("tossClientKey", tossClientKey);
        return "subscription";
    }

    @GetMapping("/mypage/payments")
    public String payments() {return "payments";}

    @GetMapping("/mypage/edit")
    public String editMember() {return "edit-member";}

    @GetMapping("/mypage/user_delete")
    public String userDelete() {return "user-delete";}
}