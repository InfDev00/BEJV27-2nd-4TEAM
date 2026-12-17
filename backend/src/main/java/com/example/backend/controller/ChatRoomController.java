package com.example.backend.controller;

import com.example.backend.model.dto.ChatRoomDto;
import com.example.backend.model.entity.ChatRoom;
import com.example.backend.model.enums.ChatRoomType;
import com.example.backend.security.ApiResponse;
import com.example.backend.service.ChatRoomService;
import jakarta.websocket.server.PathParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/chatroom")
public class ChatRoomController {
    private final ChatRoomService chatRoomService;

    @Autowired
    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    @PostMapping("/posts/{postId}")
    public ResponseEntity<ApiResponse<ChatRoomDto>> createChatRoom(@PathVariable Long postId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("채팅방 생성 성공",
                        chatRoomService.create(postId, ChatRoomType.GROUP)));
    }

    @DeleteMapping("/{roomId}/me")
    public ResponseEntity<ApiResponse<Void>> leave(@PathVariable Long roomId,
                                      @AuthenticationPrincipal Long memberId) {
        chatRoomService.leave(roomId, memberId);
        return ResponseEntity.ok(ApiResponse.success("채팅방 나가기 성공", null));
    }
}
