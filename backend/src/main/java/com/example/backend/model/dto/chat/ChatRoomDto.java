package com.example.backend.model.dto.chat;

import com.example.backend.model.entity.ChatRoomMember;
import com.example.backend.model.enums.ChatRoomType;

import java.util.List;

public record ChatRoomDto(Long id,
                          ChatRoomType roomType,
                          List<MemberDto> members,
                          List<ChatMessageResponseDto> chats) {

    public record MemberDto(Long memberId, String nickname) {
        public static MemberDto from(ChatRoomMember m) {
            return new MemberDto(m.getMember().getId(), m.getMember().getNickname());
        }
    }
}
