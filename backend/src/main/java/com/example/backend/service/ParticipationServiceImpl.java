package com.example.backend.service;

import com.example.backend.model.dto.ParticipationRequestDto;
import com.example.backend.model.dto.ParticipationResponseDto;
import com.example.backend.model.entity.Member;
import com.example.backend.model.entity.Participation;
import com.example.backend.model.entity.ParticipationStatus;
import com.example.backend.model.entity.Post;
import com.example.backend.model.repository.MemberRepository;
import com.example.backend.model.repository.ParticipationRepository;
import com.example.backend.model.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ParticipationServiceImpl implements ParticipationService {

    private final ParticipationRepository participationRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Autowired
    public ParticipationServiceImpl(ParticipationRepository participationRepository,
                                    PostRepository postRepository,
                                    MemberRepository memberRepository) {
        this.participationRepository = participationRepository;
        this.postRepository = postRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional
    public ParticipationResponseDto apply(Long postId, Long memberId, ParticipationRequestDto request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글이 존재하지 않습니다."));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("회원이 존재하지 않습니다."));

        if (!"RECRUITING".equals(post.getStatus())) {
            throw new RuntimeException("모집 중인 게시글이 아닙니다.");
        }
        if (post.getMember().getId().equals(memberId)) {
            throw new RuntimeException("자신이 쓴 게시글에는 신청할 수 없습니다.");
        }

        // 신청한 적이 없으면 새로 만든다 (상태 기본값은 APPLIED)
        Participation participation = participationRepository.findByPost_IdAndMember_Id(postId, memberId)
                .orElse(null);
        if (participation == null) {
            participation = Participation.builder()
                    .post(post)
                    .member(member)
                    .message(request.message())
                    .build();
            return
                    ParticipationResponseDto.from(participationRepository.save(participation));
        }

        // 한 게시글에 한 사람은 한 줄만 저장 가능 (UNIQUE), 취소했던 신청은 다시 대기로 바꾼다
        if (participation.getStatus() != ParticipationStatus.CANCELED) {
            throw new RuntimeException("이미 신청한 게시글입니다.");
        }
        participation.setStatus(ParticipationStatus.APPLIED);
        participation.setMessage(request.message());
        participation.setDecidedAt(null);
        return ParticipationResponseDto.from(participation);
    }
}
