package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;

public interface CommunityRepositoryCustom {
    Page<Community> search(CommunitySearchDTO cond, Pageable pageable);
}
