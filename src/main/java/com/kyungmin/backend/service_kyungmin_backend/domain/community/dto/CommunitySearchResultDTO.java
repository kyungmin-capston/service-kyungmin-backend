package com.kyungmin.backend.service_kyungmin_backend.domain.community.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CommunitySearchResultDTO {
    private List<CommunityDTO> items;
    private long totalCount;
}

