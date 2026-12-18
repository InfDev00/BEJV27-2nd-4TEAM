package com.example.backend.model.repository;

import com.example.backend.model.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    @Query("""
            SELECT c FROM ChatMessage c
            JOIN FETCH c.sender
            WHERE c.room.roomId = :roomId AND c.messageId < :before
            ORDER BY c.messageId DESC
            LIMIT :limit
            """)
    List<ChatMessage> findAllByRoomIdAndIdBefore(Long roomId, Long before, Integer limit);
}
