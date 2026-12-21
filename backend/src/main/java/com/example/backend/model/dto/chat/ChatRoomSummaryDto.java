package com.example.backend.model.dto.chat;

import com.example.backend.model.entity.ChatMessage;
import com.example.backend.model.entity.ChatRoom;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Post;
import com.example.backend.model.enums.ChatRoomType;

import java.time.LocalDateTime;

public record ChatRoomSummaryDto(Long roomId,
                                 ChatRoomType type,
                                 String title,
                                 Long postId,
                                 int memberCount,
                                 String lastContent,
                                 LocalDateTime lastAt) {

    public static ChatRoomSummaryDto fromDirect(ChatRoom room, Member partner, ChatMessage lastMessage) {
        return new ChatRoomSummaryDto(
                room.getRoomId(),
                room.getRoomType(),
                partner != null ? partner.getNickname() : "알 수 없음",
                null,
                partner != null ? 2 : 1,
                lastMessage != null ? lastMessage.getContent() : null,
                lastMessage != null ? lastMessage.getCreatedAt() : null);
    }

    public static ChatRoomSummaryDto fromGroup(ChatRoom room, int memberCount, ChatMessage lastMessage) {
        Post post = room.getPost();
        return new ChatRoomSummaryDto(
                room.getRoomId(),
                room.getRoomType(),
                post != null ? post.getTitle() : "알 수 없음",
                post != null ? post.getId() : null,
                memberCount,
                lastMessage != null ? lastMessage.getContent() : null,
                lastMessage != null ? lastMessage.getCreatedAt() : null);
    }
}
