package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostCustomRepository {
    Page<Post> findPosts(
            Integer communityId,
            Integer categoryId,
            Integer userId,
            String searchValue,
            SortTypeEnum sortType,
            Pageable pageable);

    // 3일간 인기 게시글 조회 (PostReaction 카운트와 함께)
    Page<Post> findPopularPostsWithReactionCount(LocalDateTime threeDaysAgo, Pageable pageable);
}
