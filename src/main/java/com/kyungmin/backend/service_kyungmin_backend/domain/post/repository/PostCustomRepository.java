package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostCustomRepository {
    Page<Post> findPosts(
            Integer communityId,
            Integer categoryId,
            Integer userId,
            String searchValue,
            Pageable pageable);
}
