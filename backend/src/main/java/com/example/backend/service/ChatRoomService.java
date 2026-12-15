package com.example.backend.service;

import com.example.backend.model.dto.ChatRoomDto;
import com.example.backend.model.dto.ChatRoomMemberDto;
import com.example.backend.model.dto.ChatRoomType;
import com.example.backend.model.repository.ChatRoomMemberRepository;
import com.example.backend.model.repository.ChatRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository, ChatRoomMemberRepository chatRoomMemberRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
    }

    @Transactional
    public ChatRoomDto createRoom(ChatRoomDto room, List<Long> memberIds) {
        Set<Long> ids = new HashSet<>();
        if (memberIds != null) {
            ids.addAll(memberIds);
        }

        validate(room.getRoomType(), room.getPostId(), ids);

        chatRoomRepository.save(room);

        List<ChatRoomMemberDto> members = ids.stream()
                .map(memberId -> ChatRoomMemberDto.builder()
                        .room(room)
                        .memberId(memberId)
                        .build())
                .toList();
        chatRoomMemberRepository.saveAll(members);

        return room;
    }

    private void validate(ChatRoomType roomType, Long postId, Set<Long> ids) {
        if (roomType == null) {
            throw new IllegalArgumentException("채팅방 타입은 필수입니다.");
        }
        if (roomType == ChatRoomType.DIRECT && ids.size() != 2) {
            throw new IllegalArgumentException("1:1 채팅방은 본인 포함 정확히 2명이어야 합니다.");
        }
        if (roomType == ChatRoomType.GROUP && ids.size() < 2) {
            throw new IllegalArgumentException("그룹 채팅방은 본인 포함 2명 이상이어야 합니다.");
        }
        if (postId != null && chatRoomRepository.existsByPostId(postId)) {
            throw new IllegalStateException("이미 해당 게시글의 채팅방이 존재합니다.");
        }
    }
}
