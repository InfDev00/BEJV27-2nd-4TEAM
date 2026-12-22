package com.example.backend.service;

import com.example.backend.model.dto.NotificationDto;
import com.example.backend.model.entity.Notification;
import com.example.backend.model.enums.NotificationTargetType;
import com.example.backend.model.enums.NotificationType;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {
    private final Long TIME_OUT = 600_000L; // 임의의 겂. 값을 안넣으면 영생

    // 동시 접속 고려해 List로 작성
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();
    private final NotificationRepository notificationRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository,
                               MemberRepository memberRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    // 저장은 호출측 트랜잭션에 합류, SSE 전송은 커밋 후 리스너에서 수행
    @Transactional
    public void notify(Long receiverId, Long senderId, NotificationType type,
                       NotificationTargetType targetType, Long targetId, String content) {
        if(receiverId.equals(senderId)) return;

        Notification saved = notificationRepository.save(Notification.builder()
                .receiver(memberRepository.getReferenceById(receiverId))
                .sender(senderId == null ? null : memberRepository.getReferenceById(senderId))
                .notificationType(type)
                .targetType(targetType)
                .targetId(targetId)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build());

        eventPublisher.publishEvent(NotificationDto.from(saved));
    }

    public SseEmitter subscribe(Long memberId) {
        SseEmitter emitter = new SseEmitter(TIME_OUT);
        emitters.computeIfAbsent(memberId, _ -> new CopyOnWriteArrayList<>()).add(emitter);

        Runnable remove = () -> emitters.getOrDefault(memberId, new CopyOnWriteArrayList<>()).remove(emitter);
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(e -> remove.run());

        send(emitter, "connect", "connected");
        return emitter;
    }

    public void send(NotificationDto dto) {
        emitters.getOrDefault(dto.receiverId(), List.of())
                .forEach(e -> send(e, "notification", dto));
    }

    private void send(SseEmitter emitter, String name, Object data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(name)
                    .data(data));
        } catch (IOException | IllegalStateException e) {
            emitter.completeWithError(e);
        }
    }

    @Transactional
    public void read(Long memberId, Long notificationId) {
        Notification noty = notificationRepository.findById(notificationId)
                .filter(n -> n.getReceiver().getId().equals(memberId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "알림 없음"));

        noty.setRead(true);
    }

    @Transactional
    public void readAllByIds(Long memberId, List<Long> ids) {
        if(ids.isEmpty()) return;
        notificationRepository.readAllByIds(memberId, ids);
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> findUnread(Long memberId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findUnreadByReceiverId(memberId, pageable)
                .map(NotificationDto::from);
    }
}
