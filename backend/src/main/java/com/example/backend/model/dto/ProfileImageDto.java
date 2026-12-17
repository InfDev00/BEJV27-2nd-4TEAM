package com.example.backend.model.dto;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import com.example.backend.model.entity.Member;

import java.time.LocalDateTime;

// 프로필 사진 (profile_images 테이블)
@Entity
@Table(name = "profile_images")
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
@Setter
@ToString
@Builder
public class ProfileImageDto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long id;

    // 회원 1명이 사진 여러 장을 올린다 (N:1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    @ToString.Exclude
    private Member member;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    // 사진 순서 (0이 대표 사진)
    @Column(nullable = false, columnDefinition = "TINYINT")
    @Builder.Default
    private Integer sortOrder = 0;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
