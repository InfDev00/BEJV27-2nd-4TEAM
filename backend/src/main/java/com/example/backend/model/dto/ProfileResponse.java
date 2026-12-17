package com.example.backend.model.dto;

import java.util.List;

public record ProfileResponse(
        Long memberId,
        String nickname,
        String introduction,
        List<TagResponse> interests,
        List<TagResponse> charms
) {
}
