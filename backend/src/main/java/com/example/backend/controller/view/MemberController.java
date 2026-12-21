package com.example.backend.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemberController {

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