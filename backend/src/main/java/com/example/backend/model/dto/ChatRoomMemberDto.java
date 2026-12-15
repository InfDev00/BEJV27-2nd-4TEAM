package com.example.backend.model.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chat_room_members")
public class ChatRoomMemberDto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomMemberId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private ChatRoomDto room;
    @Column(nullable = false)
    private Long memberId; // 추후 Member 엔티티 연결 시 ManyToOne 적용
    private Long lastReadMessageId;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime joinedAt;
    private LocalDateTime leftAt;

    public ChatRoomMemberDto(ChatRoomDto room, Long memberId) {
        this.room = room;
        this.memberId = memberId;
    }
}
