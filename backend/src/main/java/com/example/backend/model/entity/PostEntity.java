package com.example.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostEntity {
    // 댓글 구현을 위한 임시 구현입니다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;
    @Column(nullable = false, length = 20)
    private String matchType;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Column(length = 20)
    private String meetingPurpose;
    @Column(nullable = false, length = 50)
    private String region;
    @Column(length = 100)
    private String place;
    @Column(nullable = false)
    private LocalDateTime meetAt;
    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer maleCapacity = 1;
    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer femaleCapacity = 1;
    @Column(nullable = false, length = 20)
    private String status = "RECRUITING";
    @Column(nullable = false)
    private Integer fee = 0;
    @Column(nullable = false)
    private Integer viewCount = 0;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
