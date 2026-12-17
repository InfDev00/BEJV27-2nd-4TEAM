package com.example.backend.model.repository;

import com.example.backend.model.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    // 댓글 구현을 위한 임시 생성입니다.

    // ChatRoom에서 삭제되지 않은 post를 가져오기 위해 추가했습니다.
    Optional<Post> findByIdAndDeletedAtIsNull(Long id);
}
