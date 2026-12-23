package com.example.backend.model.entity;

import com.example.backend.model.enums.MatchType;
import com.example.backend.model.enums.PostStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostTest {

    private Post newPost() {
        Member host = Member.create("host@test.com", "pw", "민지", "민지", "FEMALE",
                LocalDate.of(1999, 1, 1), "010-0000-0000");
        return new Post(host, MatchType.MEETING, "3:3 미팅", "내용", null, "서울", null,
                LocalDateTime.now().plusDays(1), (byte) 3, (byte) 3, 0);
    }

    @Test
    void 모집중인_글은_마감할_수_있다() {
        Post post = newPost();
        post.closePost();
        assertEquals(PostStatus.CLOSED, post.getStatus());
    }

    @Test
    void 이미_마감된_글은_다시_마감할_수_없다() {
        Post post = newPost();
        post.closePost();
        assertThrows(IllegalStateException.class, post::closePost);
    }
}
