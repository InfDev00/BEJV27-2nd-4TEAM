package com.example.backend.service;

import com.example.backend.model.dto.BlockMemberResponseDto;
import com.example.backend.model.entity.Block;
import com.example.backend.model.entity.Member;
import com.example.backend.model.enums.BlockType;
import com.example.backend.model.enums.MemberStatus;
import com.example.backend.model.repository.BlockRepository;
import com.example.backend.model.repository.FollowRepository;
import com.example.backend.model.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

// 차단은 단방향이다. 차단한 회원에게만 상대가 보이지 않고, 차단당한 회원은 그대로 볼 수 있다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockService {

    private final BlockRepository blockRepository;
    private final MemberRepository memberRepository;
    private final FollowRepository followRepository;

    // 회원을 직접 차단한다.
    @Transactional
    public void block(Long blockerId, Long blockedId) {
        if (blockerId.equals(blockedId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "자기 자신은 차단할 수 없습니다.");
        }
        Member blockedUser = memberRepository.findById(blockedId)
                .filter(member -> member.getStatus() != MemberStatus.DELETED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 회원입니다."));
        if (blockRepository.existsByBlocker_IdAndBlockedUser_Id(blockerId, blockedId)) {
            throw alreadyBlocked();
        }
        save(blockerId, blockedUser, BlockType.MANUAL);
    }

    // 신고한 회원을 자동으로 차단한다. 이미 차단한 회원이면 그대로 둔다.
    @Transactional
    public void blockByReport(Long reporterId, Member reportedMember) {
        if (blockRepository.existsByBlocker_IdAndBlockedUser_Id(reporterId, reportedMember.getId())) {
            return;
        }
        save(reporterId, reportedMember, BlockType.REPORT);
    }

    // 차단을 해제한다. 차단할 때 끊긴 팔로우는 복구하지 않는다.
    @Transactional
    public void unblock(Long blockerId, Long blockedId) {
        Block block = blockRepository.findByBlocker_IdAndBlockedUser_Id(blockerId, blockedId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "차단하지 않은 회원입니다."));
        blockRepository.delete(block);
    }

    // 내가 차단한 회원 목록을 최신순으로 조회한다.
    public List<BlockMemberResponseDto> findBlocks(Long blockerId) {
        return blockRepository.findAllByBlocker_IdOrderByCreatedAtDescIdDesc(blockerId).stream()
                .map(BlockMemberResponseDto::from)
                .toList();
    }

    // 보는 사람이 차단한 회원 번호들을 조회한다. 비로그인이면 비어 있다.
    public Set<Long> findBlockedIds(Long viewerId) {
        return viewerId == null ? Set.of() : blockRepository.findBlockedIds(viewerId);
    }

    // 보는 사람이 대상 회원을 차단했으면 403 을 던진다. 반대 방향의 차단은 검사하지 않는다.
    public void validateNotBlocked(Long viewerId, Long targetId) {
        if (viewerId != null && blockRepository.existsByBlocker_IdAndBlockedUser_Id(viewerId, targetId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "차단한 회원입니다.");
        }
    }

    // 차단을 저장하고, 차단한 사람이 상대를 팔로우 중이었다면 끊는다
    private void save(Long blockerId, Member blockedUser, BlockType blockType) {
        try {
            blockRepository.saveAndFlush(Block.builder()
                    .blocker(memberRepository.getReferenceById(blockerId))
                    .blockedUser(blockedUser)
                    .blockType(blockType)
                    .build());
        } catch (DataIntegrityViolationException e) { // 동시 요청으로 UNIQUE 제약에 걸린 경우
            throw alreadyBlocked();
        }
        followRepository.findByFollower_IdAndFollowing_Id(blockerId, blockedUser.getId())
                .ifPresent(followRepository::delete);
    }

    private static ResponseStatusException alreadyBlocked() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "이미 차단한 회원입니다.");
    }
}
