package com.example.backend.service;

import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Post;
import com.example.backend.model.enums.ImageType;
import com.example.backend.model.enums.MatchType;
import com.example.backend.model.enums.PostStatus;
import com.example.backend.model.repository.ChatRoomRepository;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.ParticipationRepository;
import com.example.backend.model.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    private static final Long POST_ID = 1L;
    private static final Long HOST_ID = 1L;

    @Mock
    private PostRepository postRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PostLikeService postLikeService;

    @Mock
    private ParticipationRepository participationRepository;

    @Mock
    private ParticipationService participationService;

    @Mock
    private BlockService blockService;

    @Mock
    private ImageProcessingService imageProcessor;

    @Mock
    private LocalImageStorageService imageStorage;

    @Mock
    private ImageCleanupService imageCleanup;

    @Mock
    private ChatRoomRepository chatRoomRepository;

    @InjectMocks
    private PostService postService;

    private Post post;

    @BeforeEach
    void setUp() {
        Member host = Member.create(
                "host@test.com",
                "pw",
                "테스트",
                "테스트",
                "MALE",
                LocalDate.of(1999, 1, 1),
                "01012345678"
        );

        ReflectionTestUtils.setField(host, "id", HOST_ID);

        post = new Post(
                host,
                MatchType.MEETING,
                "테스트 미팅",
                "내용",
                null,
                "서울",
                null,
                LocalDateTime.now().plusDays(1),
                (byte) 3,
                (byte) 3,
                0
        );

        ReflectionTestUtils.setField(post, "id", POST_ID);

        post.changeImage("test.png");
        post.closePost();

        when(postRepository.findByIdForUpdate(POST_ID))
                .thenReturn(Optional.of(post));
    }

    @Test
    void 채팅방이_생성된_게시글은_모집_취소할_수_없다() {

        when(chatRoomRepository.existsByPost_Id(POST_ID))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.cancelPost(POST_ID, HOST_ID)
        );

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(PostStatus.CLOSED, post.getStatus());

        verifyNoInteractions(participationService);
    }

    @Test
    void 채팅방이_생성된_게시글은_삭제할_수_없다() {

        when(chatRoomRepository.existsByPost_Id(POST_ID))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> postService.deletePost(POST_ID, HOST_ID)
        );

        assertEquals(409, exception.getStatusCode().value());
        assertNull(post.getDeletedAt());
        assertEquals(PostStatus.CLOSED, post.getStatus());
        assertEquals("test.png", post.getImageUrl());

        verifyNoInteractions(participationService, imageCleanup);
    }

    @Test
    void 채팅방이_없으면_모집을_취소할_수_있다() {

        when(chatRoomRepository.existsByPost_Id(POST_ID))
                .thenReturn(false);

        postService.cancelPost(POST_ID, HOST_ID);

        assertEquals(PostStatus.CANCELLED, post.getStatus());

        verify(participationService).rejectAllByPost(POST_ID);
    }

    @Test
    void 채팅방이_없으면_게시글을_삭제할_수_있다() {

        when(chatRoomRepository.existsByPost_Id(POST_ID))
                .thenReturn(false);

        postService.deletePost(POST_ID, HOST_ID);

        assertEquals(PostStatus.CANCELLED, post.getStatus());
        assertNotNull(post.getDeletedAt());
        assertNull(post.getImageUrl());

        verify(participationService).rejectAllByPost(POST_ID);

        verify(imageCleanup)
                .removeAfterCommit(ImageType.POST, "test.png");
    }
}