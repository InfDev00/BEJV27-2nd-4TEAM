package com.example.backend.controller.view;

import com.example.backend.model.dto.TagResponseDto;
import com.example.backend.model.dto.member.MemberResponseDto;
import com.example.backend.model.dto.participation.ParticipationResponseDto;
import com.example.backend.service.MemberService;
import com.example.backend.service.ParticipationService;
import com.example.backend.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/posts")
public class PostViewController {

    MemberService memberService;
    ParticipationService participationService;
    ProfileService profileService;

    @Autowired
    public PostViewController(MemberService memberService,
                              ParticipationService participationService,
                              ProfileService profileService) {
        this.memberService = memberService;
        this.participationService = participationService;
        this.profileService = profileService;
    }

    @GetMapping
    public String create(@AuthenticationPrincipal Long memberId) {
        if(memberId == null) return "redirect:/login?redirect=/posts";
        return "post-form";
    }

    @GetMapping("/{postId}")
    public String detail(@PathVariable Long postId,
                         @AuthenticationPrincipal Long memberId,
                         Model model) {
        model.addAttribute("postId", postId);
        model.addAttribute("loggedIn", memberId != null);
        model.addAttribute("myId", memberId);
        return "post-detail";
    }

    @GetMapping("/{postId}/edit")
    public String edit(@PathVariable Long postId,
                       Model model) {
        model.addAttribute("postId", postId);
        return "post-form";
    }

    @GetMapping("/{postId}/applicants")
    public String applicants(@PathVariable Long postId,
                             @AuthenticationPrincipal Long memberId,
                             Model model) {

        List<ParticipationResponseDto> applicants =
                participationService.findApplicants(postId, memberId, null);

        // (N+1) 주의. 추후 조회 메서드로 교체
        Map<Long, Map<String, Object>> meta = new HashMap<>();
        for (ParticipationResponseDto p : applicants) {
            MemberResponseDto m = memberService.getMemberById(p.memberId());
            List<String> interests = profileService.findByMemberId(p.memberId()).interests()
                    .stream().map(TagResponseDto::name).toList();
            meta.put(p.memberId(), Map.of(
                    "gender", m.gender(),
                    "age", Period.between(m.birthDate(), LocalDate.now()).getYears(),
                    "interests", interests));
        }

        model.addAttribute("postId", postId);
        model.addAttribute("applicantMeta", meta);
        model.addAttribute("hostGender", memberService.getMemberById(memberId).gender());
        return "applicants";
    }
}