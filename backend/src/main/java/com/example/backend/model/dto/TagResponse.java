package com.example.backend.model.dto;

import com.example.backend.model.enums.TagType;

public record TagResponse(
    Long tagId,
    TagType tagType,
    String name
) {
    // 엔티티 -> 응답 DTO 변환
    public static TagResponse from(TagDto tag) {
        return new TagResponse(
                tag.getId(),
                tag.getTagType(),
                tag.getName()
        );
    }
}
