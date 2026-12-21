package com.example.backend.service;

import com.example.backend.model.dto.post.PostLikeResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Post;
import com.example.backend.model.entity.PostLike;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PostLikeRepository;
import com.example.backend.model.repository.PostRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Autowired
    public PostLikeService(PostLikeRepository postLikeRepository, PostRepository postRepository,
                           MemberRepository memberRepository) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
    }

    //좋아요 등록
    @Transactional
    public PostLikeResponseDto addLike(Long postId, Long memberId) {

        // 1. 로그인 여부 확인
        validateLogin(memberId);

        // 2. 게시글 조회 및 잠금
        Post post = findPostForUpdate(postId);

        // 3. 회원 조회
        Member member = findMember(memberId);


        // 4. 중복 좋아요 확인
        boolean exists = postLikeRepository
                .existsByPost_IdAndMember_Id(postId, memberId);

        // 5. 좋아요가 없는 경우에만 저장
        if (!exists) {
            PostLike postLike = new PostLike(post, member);
            postLikeRepository.saveAndFlush(postLike);
        }

        // 6. 전체 좋아요 개수 조회
        long likeCount = postLikeRepository.countByPost_Id(postId);


        // 7. 결과 반환
        return new PostLikeResponseDto(postId, likeCount, true);
    }


    //좋아요 취소
    @Transactional
    public PostLikeResponseDto removeLike(Long postId, Long memberId) {

        // 1. 로그인 여부 확인
        validateLogin(memberId);

        // 2. 게시글 조회 및 잠금
        findPostForUpdate(postId);

        // 3. 회원 조회
        findMember(memberId);

        // 4. 해당 회원의 좋아요 삭제
        postLikeRepository.deleteLike(postId, memberId);

        // 5. 전체 좋아요 개수 조회
        long likeCount = postLikeRepository.countByPost_Id(postId);

        // 6. 결과 반환
        return new PostLikeResponseDto(postId, likeCount, false);

    }

    // 개별 게시글 좋아요 정보 조회
//    public PostLikeResponseDto getLikeInfo(Long postId, Long memberId) {
//
//        // 1. 삭제되지 않은 게시글인지 확인
//        postRepository.findByIdAndDeletedAtIsNull(postId)
//                .orElseThrow(PostLikeService::postNotFound);
//
//
//        // 2. 좋아요 등록 여부 확인
//        // 비회원은 false
//        boolean liked = memberId != null
//                && postLikeRepository
//                .existsByPost_IdAndMember_Id(postId, memberId);
//
//        // 3. 전체 좋아요 개수 조회
//        long likeCount = postLikeRepository.countByPost_Id(postId);
//
//        return new PostLikeResponseDto(postId, likeCount, liked);
//    }


    public PostLikeResponseDto getLikeInfo(Long postId, Long memberId) {

        // 1. 삭제되지 않은 게시글인지 확인
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(PostLikeService::postNotFound);


        return getLikeInfoForExistingPost(post, memberId);
    }

    PostLikeResponseDto getLikeInfoForExistingPost(Post post, Long memberId){

        Long postId = post.getId();

        boolean liked = memberId != null && postLikeRepository.existsByPost_IdAndMember_Id(postId, memberId);

        long likeCount = postLikeRepository.countByPost_Id(postId);

        return new PostLikeResponseDto(postId, likeCount, liked);

    }




    //게시글 목록의 좋아요 정보 일괄 조회
    public Map<Long, PostLikeResponseDto> getLikeInfoForPosts(Collection<Long> postIds, Long memberId) {

        if (postIds.isEmpty()) {
            return Map.of();
        }

        // 게시글별 좋아요 개수 저장
        Map<Long, Long> counts = new HashMap<>();

        for (PostLikeRepository.LikeCount row : postLikeRepository.countByPostIds(postIds)) {
            counts.put(row.getPostId(), row.getLikeCount());
        }

        // 현재 회원이 좋아요를 등록한 게시글 ID
        Set<Long> likePostIds = memberId == null ? Set.of() : new HashSet<>(
                postLikeRepository.findLikedPostIds(postIds, memberId)
        );

        // 게시글 ID를 기준으로 좋아요 정보 구성
        Map<Long, PostLikeResponseDto> result = new HashMap<>();

        for (Long postId : postIds) {
            result.put(postId,
                    new PostLikeResponseDto(postId, counts.getOrDefault(postId, 0L), likePostIds.contains(postId))
            );
        }

        return result;

    }

    // 게시글 조회 및 잠금
    private Post findPostForUpdate(Long postId) {
        return postRepository.findByIdForUpdate(postId)
                .orElseThrow(PostLikeService::postNotFound);
    }

    // 회원 조회
    private Member findMember(Long memberId){
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."
                ));
    }

    // 로그인 여부 확인
    private void validateLogin(Long memberId) {
        if (memberId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "로그인이 필요합니다."
            );
        }
    }

    // 게시글 조회 실패
    private static ResponseStatusException postNotFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "게시글이 존재하지 않습니다."
        );
    }

}
