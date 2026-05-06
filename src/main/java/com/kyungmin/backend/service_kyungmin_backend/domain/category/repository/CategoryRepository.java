package com.kyungmin.backend.service_kyungmin_backend.domain.category.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;


public interface CategoryRepository extends JpaRepository<Category, Integer> {
       // 커뮤니티 ID 기준 조회 (더 많이 씀)
    List<Category> findAllByCommunityId(Integer communityId);

    //  카테고리 단건 조회 (ID + 커뮤니티 체크용)
    Category findByIdAndCommunityId(Integer id, Integer communityId);

    // 이름 기준 + 커뮤니티 기준 (중복 방지용)
    boolean existsByNameAndCommunityId(String name, Integer communityId);
}
