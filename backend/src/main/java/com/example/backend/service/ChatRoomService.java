package com.example.backend.service;

import com.example.backend.model.dto.ChatRoomDto;
import com.example.backend.model.entity.ChatRoom;
import com.example.backend.model.entity.ChatRoomMember;
import com.example.backend.model.entity.Post;
import com.example.backend.model.enums.ChatRoomType;
import com.example.backend.model.enums.ParticipationStatus;
import com.example.backend.model.enums.PostStatus;
import com.example.backend.model.repository.ChatRoomMemberRepository;
import com.example.backend.model.repository.ChatRoomRepository;
import com.example.backend.model.repository.ParticipationRepository;
import com.example.backend.model.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final PostRepository postRepository;
    private final ParticipationRepository participationRepository;

    @Autowired
    public ChatRoomService(ChatRoomRepository chatRoomRepository,
                           ChatRoomMemberRepository chatRoomMemberRepository,
                           PostRepository postRepository,
                           ParticipationRepository participationRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
        this.postRepository = postRepository;
        this.participationRepository = participationRepository;
    }

    @Transactional
    public ChatRoomDto create(Long postId, ChatRoomType roomType) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시물이 없습니다,"));

        if (post.getStatus() != PostStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "모집 마감된 게시글만 채팅방을 만들 수 있습니다.");
        }
        ChatRoom room = chatRoomRepository.save(ChatRoom.builder()
                .roomType(roomType)
                .post(post)
                .build());

        List<ChatRoomMember> members = new ArrayList<>();
        // 주선자 추가
        members.add(
                ChatRoomMember.builder()
                        .room(room)
                        .member(post.getMember())
                        .build()
        );
        // 참여자 추가
        participationRepository
                .findGuestsByPostIdAndStatus(postId, ParticipationStatus.ACCEPTED)
                .stream()
                .map(p -> ChatRoomMember
                        .builder()
                        .room(room)
                        .member(p.getMember())
                        .build())
                .forEach(members::add);

        chatRoomMemberRepository.saveAll(members);

        return new ChatRoomDto(room.getRoomId(), room.getRoomType(),
                members.stream().map(ChatRoomDto.MemberDto::from).toList());
    }

    @Transactional
    public void leave(Long roomId, Long memberId) {
        ChatRoomMember member = chatRoomMemberRepository
                .findActiveByRoomIdAndMemberId(roomId, memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 id의 활성화된 사용자가 없습니다."));

        member.setLeftAt(LocalDateTime.now());
    }
}
