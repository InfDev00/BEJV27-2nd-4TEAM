package com.example.backend.model.dto;

import java.util.List;

public record ProfileRequest(
        String introduction,
        List<Long> interestTagIds,
        List<Long> charmTagIds
) {
}
