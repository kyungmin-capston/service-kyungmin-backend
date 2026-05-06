package com.kyungmin.backend.service_kyungmin_backend.domain.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    //카테고리 단건조회
    
    //커뮤니티별 카테고리
}
