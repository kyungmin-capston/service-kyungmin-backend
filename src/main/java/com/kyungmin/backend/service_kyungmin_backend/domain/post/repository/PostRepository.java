package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostRepository extends JpaRepository<Post, Integer>, PostCustomRepository {
    // 게시글 단건 조회
    Optional<Post> findByIdAndDeletedAtIsNull(Integer id);

    // 커뮤니티별 게시글 조회
    Page<Post> findByCommunity_IdAndDeletedAtIsNull(Integer communityId, Pageable pageable);

    // 카테고리별 게시글 조회
    Page<Post> findByCategory_IdAndDeletedAtIsNull(Integer categoryId, Pageable pageable);

    // 유저별 게시글 조회
    Page<Post> findByUser_IdAndDeletedAtIsNull(Integer userId, Pageable pageable);

    // 3일간 인기 게시글 조회 (PostReaction 카운트와 함께)
    Page<Post> findPopularPostsWithReactionCount(LocalDateTime threeDaysAgo, Pageable pageable);

    
}
