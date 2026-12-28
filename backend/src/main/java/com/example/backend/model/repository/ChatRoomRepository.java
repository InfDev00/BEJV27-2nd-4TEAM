package com.example.backend.model.repository;

import com.example.backend.model.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    @Query("""
            SELECT c FROM ChatRoom c
            JOIN ChatRoomMember cm
                ON c.roomId = cm.room.roomId
                    AND cm.member.id = :memberId
                    AND cm.leftAt IS NULL
            """)
    List<ChatRoom> findAllByMemberId(Long memberId);
}
