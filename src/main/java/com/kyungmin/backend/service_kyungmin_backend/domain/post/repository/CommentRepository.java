package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    List<Comment> findByPostIdAndDeletedAtIsNullOrderByCreatedAtAsc(Integer postId);

    Optional<Comment> findByIdAndPostIdAndDeletedAtIsNull(Integer id, Integer postId);
}
