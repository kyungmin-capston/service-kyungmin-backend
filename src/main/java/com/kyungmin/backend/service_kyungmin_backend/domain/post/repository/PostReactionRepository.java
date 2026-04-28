package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.PostReaction;

public interface PostReactionRepository extends JpaRepository<PostReaction, Integer> {
    Optional<PostReaction> findByPostIdAndUserId(Integer postId, Integer userId);
}

