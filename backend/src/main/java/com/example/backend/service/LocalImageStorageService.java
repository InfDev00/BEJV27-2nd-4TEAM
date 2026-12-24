package com.example.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class LocalImageStorageService {

    // 저장된 이미지 파일명 형식
    private static final Pattern KEY = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-"
                    + "[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)"
    );

    private final Path root;

    public LocalImageStorageService(
            @Value("${heartbit.profile-image.storage-root}")
            String directory
    ) {
        this.root = Path.of(directory)
                .toAbsolutePath()
                .normalize();
    }

    // 이미지 파일 저장
    public String save(byte[] content, String extension)
            throws IOException {

        // 1. 저장 폴더 생성
        Files.createDirectories(root);

        // 2. UUID를 이용한 고유 파일명 생성
        String key = UUID.randomUUID() + "." + extension;

        // 3. 저장 경로 검증
        Path target = resolve(key);

        // 4. 기존 파일을 덮어쓰지 않도록 신규 파일 생성
        Files.createFile(target);

        try {

            // 5. 이미지 데이터 저장
            Files.write(
                    target,
                    content,
                    StandardOpenOption.WRITE,
                    LinkOption.NOFOLLOW_LINKS
            );

            return key;

        } catch (IOException | RuntimeException e) {

            // 파일 저장 실패 시 불완전한 파일 정리
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanup) {
                e.addSuppressed(cleanup);
            }

            throw e;
        }
    }

    // 이미지 파일 조회
    public byte[] read(String key) throws IOException {

        try (InputStream in = Files.newInputStream(
                resolve(key),
                LinkOption.NOFOLLOW_LINKS
        )) {
            return in.readAllBytes();
        }
    }

    // 이미지 파일 삭제
    public void delete(String key) throws IOException {

        Files.deleteIfExists(resolve(key));
    }

    // 파일명 및 저장 경로 검증
    private Path resolve(String key) throws IOException {

        // 1. 허용된 파일명인지 확인
        if (key == null || !KEY.matcher(key).matches()) {
            throw new IOException("올바르지 않은 이미지 파일명입니다.");
        }

        // 2. 저장 경로 구성
        Path path = root.resolve(key).normalize();

        // 3. 저장소 외부 경로 접근 방지
        if (!path.startsWith(root)) {
            throw new IOException("올바르지 않은 이미지 경로입니다.");
        }

        return path;
    }
}