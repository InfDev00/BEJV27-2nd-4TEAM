package com.example.backend.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 회원 (members 테이블)
@Entity
@Table(name = "members")
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
@Setter
@ToString
@Builder
public class MemberDto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    // 요청으로 받기만 하고, 응답(JSON)과 로그에는 안 나가게
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 30)
    private String name;

    @Column(nullable = false, length = 30, unique = true)
    private String nickname;

    // enum 이름 그대로 문자열로 저장 (MALE, FEMALE)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    // READ_ONLY : 요청에 role 을 넣어 보내도 무시한다
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Role role = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private MemberStatus status = MemberStatus.ACTIVE;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // 탈퇴한 시각 (탈퇴 전에는 null)
    private LocalDateTime deletedAt;
}
