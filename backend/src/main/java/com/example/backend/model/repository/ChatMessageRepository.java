package com.example.backend.model.repository;

import com.example.backend.model.dto.ChatMessageDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessageDto, Long> {
}
