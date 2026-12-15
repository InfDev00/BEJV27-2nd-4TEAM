package com.example.backend.controller;

import com.example.backend.model.dto.ChatRoomDto;
import com.example.backend.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chatroom")
public class ChatRoomController {
    private final ChatRoomService chatRoomService;

    @Autowired
    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    // form 예: roomType=GROUP&postId=5&memberIds=3&memberIds=7
    @PostMapping("/create")
    public String createChatRoom(ChatRoomDto dto, @RequestParam List<Long> memberIds) {
        chatRoomService.createRoom(dto, memberIds);
        return ""; // 미정
    }
}
