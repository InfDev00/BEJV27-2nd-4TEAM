package com.example.backend.service;

import com.example.backend.model.dto.TagDto;
import com.example.backend.model.dto.TagResponse;
import com.example.backend.model.enums.TagType;
import com.example.backend.model.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class TagService {

    private final TagRepository tagRepository;

    public List<TagResponse> findAll(TagType type) {
        List<TagDto> tags = (type == null)
                ? tagRepository.findAll()
                : tagRepository.findByTagType(type);

        return tags.stream()
                .map(TagResponse::from)
                .toList();
    }
}
