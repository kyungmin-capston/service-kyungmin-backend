package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostRepository extends JpaRepository<Post, Integer> {
    // 게시글 단건 조회, 권한 체크
    Optional<Post> findByIdAndUser_IdAndDeletedAtIsNull(Integer id, Integer userId);

    // 커뮤니티별 게시글 조회
    Page<Post> findByCommunity_IdAndDeletedAtIsNull(Integer communityId, Pageable pageable);

    // 카테고리별 게시글 조회
    Page<Post> findByCategory_IdAndDeletedAtIsNull(Integer categoryId, Pageable pageable);

    // 유저별 게시글 조회
    Page<Post> findByUser_IdAndDeletedAtIsNull(Integer userId, Pageable pageable);
}