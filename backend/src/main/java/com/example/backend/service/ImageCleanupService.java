package com.example.backend.service;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ImageCleanupService {

    private static final Logger log =
            LoggerFactory.getLogger(ImageCleanupService.class);

    private final LocalImageStorageService storage;

    // 삭제에 실패한 파일 목록
    private final Set<String> pendingDeletes =
            ConcurrentHashMap.newKeySet();

    // DB 롤백 시 새로 저장한 파일 삭제
    public void removeOnRollback(String key) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status == STATUS_ROLLED_BACK) {

                                    removeOrRetry(key);

                                } else if (status == STATUS_UNKNOWN) {

                                    log.error(
                                            "이미지 트랜잭션 결과 확인 필요: {}",
                                            key
                                    );
                                }
                            }
                        });
    }

    // DB 커밋 성공 이후 기존 파일 삭제
    public void removeAfterCommit(String key) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                removeOrRetry(key);
                            }
                        });
    }

    // 파일 삭제 및 실패 처리
    public void removeOrRetry(String key) {

        try {

            storage.delete(key);

            pendingDeletes.remove(key);

        } catch (IOException | RuntimeException e) {

            pendingDeletes.add(key);

            log.error(
                    "이미지 파일 삭제 실패. 재시도 예정: {}",
                    key,
                    e
            );
        }
    }

    // 삭제 실패한 파일을 1분마다 재시도
    @Scheduled(fixedDelay = 60_000)
    public void retryFailedDeletes() {

        for (String key : pendingDeletes) {
            removeOrRetry(key);
        }
    }
}