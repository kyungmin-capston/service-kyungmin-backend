package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;

public interface CommunityRepository extends JpaRepository<Community, Integer> {
}
