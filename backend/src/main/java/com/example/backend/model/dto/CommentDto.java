package com.example.backend.model.dto;

import com.example.backend.model.entity.CommentEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 댓글 요청/응답 공용 DTO.
 * 요청: content, parentId 만 사용 (나머지 필드는 서버에서 무시)
 * 응답: 서버가 from() 으로 전체 필드를 채움
 */
public record CommentDto(
        Long id,
        Long parentId,
        Long memberId,
        String nickname,
        @NotBlank @Size(max = 500) String content,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<CommentDto> children
) {
    private static final String DELETED_CONTENT = "삭제된 댓글입니다";

    public static CommentDto from(CommentEntity c, List<CommentDto> replies) {
        boolean deleted = c.getDeletedAt() != null;
        return new CommentDto(
                c.getId(),
                c.getParent() == null ? null : c.getParent().getId(),
                c.getMember().getId(),
                c.getMember().getNickname(),
                deleted ? DELETED_CONTENT : c.getContent(),
                deleted,
                c.getCreatedAt(),
                c.getUpdatedAt(),
                replies
        );
    }

    public static CommentDto from(CommentEntity c) {
        return from(c, List.of());
    }
}
