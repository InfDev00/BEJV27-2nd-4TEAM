package com.example.backend.model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "members")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long id;
    @Column(nullable = false, length = 100, unique = true)
    private String email;
    @Column(nullable = false, length = 255)
    private String password;
    @Column(length = 30)
    private String name;
    @Column(nullable = false, length = 30, unique = true)
    private String nickname;
    @Column(nullable = false, length = 10)
    private String gender;
    @Column(nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false, length = 20, unique = true)
    private String phone;
    @Column(nullable = false, length = 20)
    private String role;

    public static Member create(String email, String password, String name, String nickname, String gender,
                                LocalDate birthDate, String phone) {
        Member member = new Member();
        member.email = email;
        member.password = password;
        member.name = name;
        member.nickname = nickname;
        member.gender = gender;
        member.birthDate = birthDate;
        member.phone = phone;
        member.role = "ROLE_USER";

        return member;
    }

    public void change(String nickname, String password) {
        if (nickname != null) this.nickname = nickname;
        if (password != null) this.password = password;
    }

}
