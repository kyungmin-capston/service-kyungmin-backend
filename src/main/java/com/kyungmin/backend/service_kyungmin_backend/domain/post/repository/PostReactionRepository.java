package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.PostReaction;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.type.PostReactionType;

public interface PostReactionRepository extends JpaRepository<PostReaction, Integer> {
    Optional<PostReaction> findByPostIdAndUserId(Integer postId, Integer userId);

    //게시글 좋아요 수 조회
    Integer countByPostId(Integer postId);

    // 게시글 좋아요 타입별 갯수 조회
    Integer countByPostIdAndType(Integer postId, PostReactionType type);
}

