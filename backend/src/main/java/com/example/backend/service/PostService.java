package com.example.backend.service;

import com.example.backend.model.dto.post.*;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Post;
import com.example.backend.model.enums.MatchType;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.model.enums.ParticipationStatus;
import com.example.backend.model.enums.PostStatus;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.PostRepository;
import com.example.backend.model.repository.ParticipationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final PostLikeService postLikeService;
    private final ParticipationRepository participationRepository;
    private final ParticipationService participationService;
    private final BlockService blockService;


    @Autowired
    public PostService(PostRepository postRepository, MemberRepository memberRepository,
                       PostLikeService postLikeService, ParticipationRepository participationRepository,
                       ParticipationService participationService, BlockService blockService) {
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
        this.postLikeService = postLikeService;
        this.participationRepository = participationRepository;
        this.participationService = participationService;
        this.blockService = blockService;
    }


    // 게시글 작성 메서드
    @Transactional
    public Long createPost(Long memberId, PostCreateRequestDto request) {


        // 1. 작성자 조회
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "회원이 존재하지 않습니다."
                ));

        // 2. 매칭 유형 검증
        if (request.matchType() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "매칭 유형을 선택해 주세요."
            );
        }

        // 매칭이 미팅일 경우, 일반 유저 개설 제한
        if (request.matchType() == MatchType.MEETING && member.getRole() == MemberRole.USER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "주선자만 미팅을 개설할 수 있습니다.");
        }

        //3. 모집 인원 검증
        byte maleCapacity = validateCapacity(request.maleCapacity());
        byte femaleCapacity = validateCapacity(request.femaleCapacity());

        validateMatchCapacity(
                request.matchType(), maleCapacity, femaleCapacity
        );

        // 4. 참가비 미 입력시 0원
        int fee = request.fee() == null ? 0 : request.fee();


        // 5. Post Entity 생성
        Post post;

        try {
            post = Post.builder()
                    .member(member)
                    .matchType(request.matchType())
                    .title(request.title())
                    .content(request.content())
                    .meetingPurpose(request.meetingPurpose())
                    .region(request.region())
                    .place(request.place())
                    .meetAt(request.meetAt())
                    .maleCapacity(maleCapacity)
                    .femaleCapacity(femaleCapacity)
                    .fee(fee)
                    .build();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }

        //6. 게시글 저장
        Post savedPost = postRepository.save(post);

        //7. 생성된 게시글 ID 반환
        return savedPost.getId();

    }

    // 모집인원 검증 메서드
    private byte validateCapacity(Integer capacity) {
        if (capacity == null || capacity < 0 || capacity > Byte.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "모집 인원이 올바르지 않습니다."
            );
        }
        return capacity.byteValue();
    }

    private void validateMatchCapacity(
            MatchType matchType,
            byte maleCapacity,
            byte femaleCapacity
    ) {
        if (matchType == MatchType.BLIND_DATE
                && (maleCapacity != 1 || femaleCapacity != 1)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "소개팅은 남녀 각 1명으로 모집해야 합니다. "
            );
        }
    }

    private void validateAcceptedCapacity(Post post, byte maleCapacity, byte femaleCapacity) {

        long maleAccepted = participationRepository.countByPost_IdAndHostFalseAndStatusAndMember_Gender(
                post.getId(), ParticipationStatus.ACCEPTED, "MALE");

        long femaleAccepted = participationRepository.countByPost_IdAndHostFalseAndStatusAndMember_Gender(
                post.getId(), ParticipationStatus.ACCEPTED, "FEMALE");

        // 소개팅은 작성자도 모집인원에 포함한다.
        if (post.getMatchType() == MatchType.BLIND_DATE) {
            String gender = post.getMember().getGender();

            if ("MALE".equals(gender)) {
                maleAccepted++;
            } else if ("FEMALE".equals(gender)) {
                femaleAccepted++;
            }
        }

        // 수락한 인원보다 적은 정원으로 수정 불가
        if (maleCapacity < maleAccepted || femaleCapacity < femaleAccepted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 수락한 인원보다 모집 정원을 줄일 수 없습니다."
            );
        }
    }


    // 게시글 조회 메서드
    public Page<PostListResponseDto> getPosts(PostSearchRequestDto request, Pageable pageable, Long memberId) {

        String region = normalizeSearchText(request.region());
        String keyword = normalizeSearchText(request.keyword());


        Page<PostListQueryDto> posts = postRepository.searchPostList(
                request.matchType(),
                request.status(),
                region,
                keyword,
                memberId,
                pageable
        );

        // 게시글별 좋아요 정보 일괄조회
        Map<Long, PostLikeResponseDto> likeInfo =
                postLikeService.getLikeInfoForPosts(
                        posts.getContent()
                                .stream()
                                .map(PostListQueryDto::postId)
                                .toList(),
                        memberId
                );


        return posts.map(post -> toListResponseDto(post, likeInfo.get(post.postId())));
    }

    // 검색어를 처리하기 위한 메서드.
    private String normalizeSearchText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    // 목록 조회 DTO와 좋아요 정보를 최종 응답 DTO로 변환한다.
    private PostListResponseDto toListResponseDto(
            PostListQueryDto post,
            PostLikeResponseDto likeInfo
    ) {
        return new PostListResponseDto(
                post.postId(),
                post.memberId(),
                post.nickname(),
                post.matchType(),
                post.title(),
                post.region(),
                post.meetAt(),
                post.maleCapacity(),
                post.femaleCapacity(),
                post.status(),
                post.fee(),
                post.viewCount(),
                post.createdAt(),
                post.closedAt(),
                likeInfo.likeCount(),
                likeInfo.liked()
        );
    }

    // 상세조회메서드
    @Transactional
    public PostDetailResponseDto getPost(Long postId, Long memberId) {

        // 1. 조회수 증가
        int updatedRows = postRepository.increaseViewCount(postId);

        // 2. 존재하지 않거나 삭제된 게시글 확인
        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "게시글이 존재하지 않습니다."
            );
        }

        // 3. 조회수가 반영된 게시글 조회
        Post post = findPost(postId);

        // 어느 한쪽이라도 차단했으면 글을 볼 수 없다 (예외가 나면 조회수 증가도 롤백된다)
        blockService.validateContentVisible(memberId, post.getMember().getId());

        // 4. 좋아요 정보 조회
        PostLikeResponseDto likeInfo = postLikeService.getLikeInfoForExistingPost(post, memberId);


        // 5. 상세 응답 DTO로 변환
        return toDetailResponseDto(post, likeInfo);
    }

    private Post findPost(Long postId) {

        return postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "게시글이 존재하지 않습니다."
                ));
    }

    // 게시글 조회 및 잠금
    private Post findPostForUpdate(Long postId) {
        return postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "게시글이 존재하지 않습니다."
                ));
    }


    private PostDetailResponseDto toDetailResponseDto(Post post, PostLikeResponseDto likeInfo) {

        return new PostDetailResponseDto(
                post.getId(),
                post.getMember().getId(),
                post.getMember().getNickname(),
                post.getMatchType(),
                post.getTitle(),
                post.getContent(),
                post.getMeetingPurpose(),
                post.getRegion(),
                post.getPlace(),
                post.getMeetAt(),
                post.getMaleCapacity(),
                post.getFemaleCapacity(),
                countAccepted(post, "MALE"),
                countAccepted(post, "FEMALE"),
                post.getStatus(),
                post.getFee(),
                post.getViewCount(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getClosedAt(),
                likeInfo.likeCount(),
                likeInfo.liked()
        );
    }

    private int countAccepted(Post post, String gender) {
        long accepted = participationRepository.countByPost_IdAndHostFalseAndStatusAndMember_Gender(
                post.getId(), ParticipationStatus.ACCEPTED, gender);

        // 소개팅은 주선자 포함 처리
        if (post.getMatchType() == MatchType.BLIND_DATE && gender.equals(post.getMember().getGender())) {
            accepted++;
        }
        return (int) accepted;
    }

    //게시글 수정 메서드
    @Transactional
    public void updatePost(Long postId, Long memberId, PostUpdateRequestDto request) {

        // 1. 기존 게시글 조회
        Post post = findPostForUpdate(postId);

        // 2. 작성자 권한 확인
        validateAuthor(post, memberId);

        // 3. 모집 인원 검증
        byte maleCapacity = validateCapacity(request.maleCapacity());
        byte femaleCapacity = validateCapacity(request.femaleCapacity());

        validateMatchCapacity(
                post.getMatchType(), maleCapacity, femaleCapacity
        );
        if (post.getMaleCapacity() != maleCapacity || post.getFemaleCapacity() != femaleCapacity) {
            validateAcceptedCapacity(post, maleCapacity, femaleCapacity);
        }

        // 4. 참가비 미입력 시 0원
        int fee = request.fee() == null ? 0 : request.fee();

        // 5. 게시글 정보 수정
        try {
            post.updatePost(
                    request.title(),
                    request.content(),
                    request.meetingPurpose(),
                    request.region(),
                    request.place(),
                    request.meetAt(),
                    maleCapacity,
                    femaleCapacity,
                    fee
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage()
            );
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, e.getMessage()
            );
        }
    }

    // 게시글 작성자 권한 검증
    private void validateAuthor(Post post, Long memberId) {

        if (!post.getMember().getId().equals(memberId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "게시글 작성자만 해당 기능을 이용할 수 있습니다."
            );
        }
    }

    // 게시글 모집 마감 메서드
    @Transactional
    public void closePost(Long postId, Long memberId) {

        // 1. 기존 게시글 조회
        Post post = findPostForUpdate(postId);

        // 2. 작성자 권한 확인
        validateAuthor(post, memberId);

        // 3. 모집 마감 처리
        try {
            post.closePost();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }
    }

    @Transactional
    public void reopenPost(Long postId, Long memberId) {

        // 1. 게시글 조회 및 잠금
        Post post = findPostForUpdate(postId);

        // 2. 작성자 권한 확인
        validateAuthor(post, memberId);

        int maleCount = countAccepted(post, "MALE");
        int femaleCount = countAccepted(post, "FEMALE");
        if(post.getMatchType() == MatchType.BLIND_DATE
            && maleCount == femaleCount && maleCount == 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "매칭이 확정된 소개팅은 다시 모집할 수 없습니다.");
        }

        // 3. 모집 재개 처리
        try {
            post.reopenPost();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, e.getMessage()
            );
        }
    }

    // 게시글 모집 취소 메서드
    @Transactional
    public void cancelPost(Long postId, Long memberId) {

        // 1. 기존 게시글 조회
        Post post = findPostForUpdate(postId);

        // 2. 작성자 권한 확인
        validateAuthor(post, memberId);

        // 3. 모집 취소
        cancelRecruitment(post);
    }

    // 모집 취소 및 참여자 일괄 거절
    private void cancelRecruitment(Post post) {
        try {
            post.cancelPost();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }
        participationService.rejectAllByPost(post.getId());
    }


    // 게시글 논리 삭제 메서드
    @Transactional
    public void deletePost(Long postId, Long memberId) {

        // 1. 기존 게시글 조회
        Post post = findPostForUpdate(postId);

        // 2. 작성자 권한 확인
        validateAuthor(post, memberId);

        // 아직 모집이 취소되지 않았다면 모집 취소 처리
        if (post.getStatus() != PostStatus.CANCELLED) {
            cancelRecruitment(post);
        }

        // 3. 게시글 논리 삭제
        post.deletePost();
    }

}
