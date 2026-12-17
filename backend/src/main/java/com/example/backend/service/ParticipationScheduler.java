package com.example.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ParticipationScheduler {

    private final ParticipationService service;

    @Autowired
    public ParticipationScheduler(ParticipationService service) {
        this.service = service;
    }

    // 1분 (60,000ms) 마다 실행
    @Scheduled(fixedDelay = 60000)
    public void rejectExpired() {
        service.rejectExpired();
    }
}
