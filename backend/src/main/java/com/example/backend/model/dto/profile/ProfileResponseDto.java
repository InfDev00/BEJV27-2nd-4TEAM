package com.example.backend.model.dto.profile;

import com.example.backend.model.dto.TagResponseDto;

import java.util.List;

public record ProfileResponseDto(
        Long memberId,
        String nickname,
        String introduction,
        List<TagResponseDto> interests,
        List<TagResponseDto> charms,
        long followerCount,
        long followingCount,
        boolean followedByMe,
        Double hostRatingAvg,
        Long hostRatingCnt
) {
}
