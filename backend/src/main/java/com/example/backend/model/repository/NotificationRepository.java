package com.example.backend.model.repository;

import com.example.backend.model.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Modifying
    @Query("""
    UPDATE Notification n
    SET n.isRead = TRUE
    WHERE n.receiver.id = :receiverId
    AND n.id IN :ids
    AND n.isRead = FALSE
""")
    void readAllByIds(Long receiverId, List<Long> ids);

    @Query("""
    SELECT n FROM Notification n
    WHERE n.receiver.id = :receiverId AND n.isRead = FALSE
    ORDER BY n.id DESC
""")
    Page<Notification> findUnreadByReceiverId(Long receiverId, Pageable pageable);
}
