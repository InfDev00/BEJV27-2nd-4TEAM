package com.example.backend.model.repository;

import com.example.backend.model.entity.PostEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<PostEntity, Long> {
    // 댓글 구현을 위한 임시 생성입니다.
}
