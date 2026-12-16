package com.example.backend.service;

import com.example.backend.model.dto.CommentDto;
import com.example.backend.model.entity.CommentEntity;
import com.example.backend.model.entity.PostEntity;
import com.example.backend.model.repository.CommentRepository;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public CommentDto create(Long postId, Long memberId, CommentDto dto) {
        PostEntity post = postRepository.findById(postId)
                .filter(p -> p.getDeletedAt() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글 없음"));

        CommentEntity parent = null;
        if (dto.parentId() != null) {
            parent = findActive(dto.parentId());
            if (!parent.getPost().getId().equals(postId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "다른 게시글의 댓글에는 답글을 달 수 없음");
            }
            if (parent.getParent() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "대댓글에는 답글을 달 수 없음");
            }
        }

        CommentEntity comment = CommentEntity.builder()
                .post(post)
                .member(memberRepository.getReferenceById(memberId))
                .parent(parent)
                .content(dto.content())
                .build();
        return CommentDto.from(commentRepository.saveAndFlush(comment));
    }

    public List<CommentDto> getList(Long postId) {
        List<CommentEntity> all = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        HashMap<Long, List<CommentDto>> childMap = new HashMap<>();
        List<CommentDto> result = new ArrayList<>();

        for (CommentEntity entity : all) {
            // 해당 entity에 부모가 존재하는 경우 childMap에 추가
            if (entity.getParent() != null) {
                childMap.computeIfAbsent(entity.getParent().getId(), _ -> new ArrayList<>())
                        .add(CommentDto.from(entity));
            }
            // 부모가 없는 경우 결과에 추가
            else {
                result.add(CommentDto.from(entity,
                        childMap.computeIfAbsent(entity.getId(), _ -> new ArrayList<>())));
            }
        }

        return result;
    }

    @Transactional
    public CommentDto update(Long commentId, Long memberId, CommentDto dto) {
        CommentEntity comment = findOwned(commentId, memberId);
        comment.setContent(dto.content());
        // updatedAt 반영
        commentRepository.flush();
        return CommentDto.from(comment);
    }

    @Transactional
    public void delete(Long commentId, Long memberId) {
        findOwned(commentId, memberId).setDeletedAt(LocalDateTime.now());
    }

    private CommentEntity findActive(Long commentId) {
        return commentRepository.findById(commentId)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "삭제된 상태입니다."));
    }

    private CommentEntity findOwned(Long commentId, Long memberId) {
        CommentEntity comment = findActive(commentId);
        if (!comment.getMember().getId().equals(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "작성자만 가능합니다.");
        }
        return comment;
    }
}
