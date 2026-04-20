package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}
