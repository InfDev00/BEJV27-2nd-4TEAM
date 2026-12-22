package com.example.backend.service;

import com.example.backend.model.dto.CommentDto;
import com.example.backend.model.entity.Comment;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Post;
import com.example.backend.model.enums.NotificationTargetType;
import com.example.backend.model.enums.NotificationType;
import com.example.backend.model.repository.CommentRepository;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// update/delete 의 post 존재 검증 + Filter 에러 처리 확인용 단위 테스트
class CommentServiceTest {

    static final Long POST_ID = 1L, OTHER_POST_ID = 2L, OWNER_ID = 10L, OTHER_ID = 20L, COMMENT_ID = 100L;

    CommentRepository commentRepository = mock(CommentRepository.class);
    PostRepository postRepository = mock(PostRepository.class);
    MemberRepository memberRepository = mock(MemberRepository.class);
    NotificationService notificationService = mock(NotificationService.class);
    CommentService service = new CommentService(commentRepository, postRepository, memberRepository, notificationService);

    Post post = mock(Post.class);
    Member owner = mock(Member.class);
    Comment comment;

    @BeforeEach
    void setUp() {
        when(post.getId()).thenReturn(POST_ID);
        when(owner.getId()).thenReturn(OWNER_ID);
        comment = Comment.builder().id(COMMENT_ID).post(post).member(owner).content("원본").build();
        when(postRepository.findById(POST_ID)).thenReturn(Optional.of(post));
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(comment));
    }

    static CommentDto body(String content) {
        return new CommentDto(null, null, null, null, content, null, null, null, null);
    }

    static HttpStatus statusOf(Runnable r) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, r::run);
        return HttpStatus.valueOf(e.getStatusCode().value());
    }

    // ---- create 알림 수신자 ----
    @Test void create_댓글은_게시글작성자에게_알림() {
        Member postOwner = mock(Member.class);
        when(postOwner.getId()).thenReturn(30L);
        when(post.getMember()).thenReturn(postOwner);
        verifyNotified(body("댓글"), 30L);
    }

    @Test void create_답글은_부모댓글작성자에게_알림() {
        verifyNotified(new CommentDto(null, COMMENT_ID, null, null, "답글", null, null, null, null), OWNER_ID);
    }

    void verifyNotified(CommentDto dto, Long receiverId) {
        Member writer = mock(Member.class);
        when(memberRepository.getReferenceById(OTHER_ID)).thenReturn(writer);
        when(commentRepository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        service.create(POST_ID, OTHER_ID, dto);
        verify(notificationService).notify(eq(receiverId), eq(OTHER_ID), eq(NotificationType.COMMENT),
                eq(NotificationTargetType.POST), eq(POST_ID), anyString());
    }

    // ---- update ----
    @Test void update_게시물없음_404() {
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(999L, COMMENT_ID, OWNER_ID, body("수정"))));
    }

    @Test void update_게시물없음과_빈내용이_겹치면_404가_우선() {
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(999L, COMMENT_ID, OWNER_ID, body(" "))));
    }

    @Test void update_빈내용_400() {
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> service.update(POST_ID, COMMENT_ID, OWNER_ID, body(" "))));
    }

    @Test void update_댓글없음_404() {
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(POST_ID, 999L, OWNER_ID, body("수정"))));
    }

    @Test void update_삭제된댓글_404() {
        comment.setDeletedAt(LocalDateTime.now());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(POST_ID, COMMENT_ID, OWNER_ID, body("수정"))));
    }

    @Test void update_작성자아님_403() {
        assertEquals(HttpStatus.FORBIDDEN, statusOf(() -> service.update(POST_ID, COMMENT_ID, OTHER_ID, body("수정"))));
    }

    @Test void update_다른게시물의댓글_404() {
        when(postRepository.findById(OTHER_POST_ID)).thenReturn(Optional.of(mock(Post.class)));
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(OTHER_POST_ID, COMMENT_ID, OWNER_ID, body("수정"))));
    }

    @Test void update_성공() {
        CommentDto result = service.update(POST_ID, COMMENT_ID, OWNER_ID, body("수정"));
        assertEquals("수정", result.content());
        verify(commentRepository).flush();
    }

    @Test void update_삭제된게시물_404() {
        when(post.getDeletedAt()).thenReturn(LocalDateTime.now());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.update(POST_ID, COMMENT_ID, OWNER_ID, body("수정"))));
    }

    // ---- delete ----
    @Test void delete_게시물없음_404() {
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.delete(999L, COMMENT_ID, OWNER_ID)));
    }

    @Test void delete_작성자아님_403() {
        assertEquals(HttpStatus.FORBIDDEN, statusOf(() -> service.delete(POST_ID, COMMENT_ID, OTHER_ID)));
    }

    @Test void delete_이미삭제됨_404() {
        comment.setDeletedAt(LocalDateTime.now());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.delete(POST_ID, COMMENT_ID, OWNER_ID)));
    }

    @Test void delete_성공() {
        service.delete(POST_ID, COMMENT_ID, OWNER_ID);
        assertNotNull(comment.getDeletedAt());
    }

    @Test void delete_삭제된게시물_404() {
        when(post.getDeletedAt()).thenReturn(LocalDateTime.now());
        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> service.delete(POST_ID, COMMENT_ID, OWNER_ID)));
    }
}
