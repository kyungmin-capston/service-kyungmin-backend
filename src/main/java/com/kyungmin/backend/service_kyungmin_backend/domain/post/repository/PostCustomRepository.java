package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostCustomRepository {
    Page<Post> searchByKeyword(String keyword, Pageable pageable);

    Page<Post> searchByCommunity(Integer communityId, String keyword, Pageable pageable);

    Page<Post> searchByCategory(Integer categoryId, String keyword, Pageable pageable);
}
