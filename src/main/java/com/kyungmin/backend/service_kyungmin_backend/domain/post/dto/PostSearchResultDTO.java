package com.kyungmin.backend.service_kyungmin_backend.domain.post.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PostSearchResultDTO {
    private List<PostDTO> items;
    private long totalCount;
}
