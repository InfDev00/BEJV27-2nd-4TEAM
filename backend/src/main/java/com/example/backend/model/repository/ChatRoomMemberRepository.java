package com.example.backend.model.repository;

import com.example.backend.model.dto.ChatRoomMemberDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMemberDto, Long> {
}
