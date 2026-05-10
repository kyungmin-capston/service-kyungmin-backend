package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchConditionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;

public interface CommunityRepositoryCustom {
    Page<CommunitySearchDTO> search(CommunitySearchConditionDTO cond, Pageable pageable);
}
