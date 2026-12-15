package com.example.backend.model.repository;

import com.example.backend.model.dto.ChatRoomDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoomDto, Long> {
    boolean existsByPostId(Long postId);
}
