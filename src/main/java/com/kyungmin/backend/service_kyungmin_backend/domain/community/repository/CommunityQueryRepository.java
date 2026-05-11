package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;

public interface CommunityQueryRepository {

    Page<CommunitySearchDTO> searchCommunities(
            Integer userId,
            Integer regionId,
            Integer regionDetailId,
            String keyword,
            SortTypeEnum sortType,
            Pageable pageable
    );

    CommunityDetailDTO getCommunity(Integer userId, Integer communityId);
}