package com.example.backend.model.dto.member;

import com.example.backend.model.entity.Member;

import java.time.LocalDate;

public record MemberResponseDto(Long id, String email, String nickname, String name, LocalDate birthDate) {

    public static MemberResponseDto from(Member member) {
        return new MemberResponseDto(member.getId(), member.getEmail(), member.getNickname(), member.getName()
                , member.getBirthDate());
    }
}
