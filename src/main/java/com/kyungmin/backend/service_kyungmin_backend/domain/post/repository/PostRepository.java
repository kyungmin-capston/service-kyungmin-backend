package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;

public interface PostRepository extends JpaRepository<Post, Integer> {
    // 게시글 단건 조회
    Optional<Post> findByIdAndDeletedAtIsNull(Integer id);

    // 커뮤니티별 게시글 조회
    Page<Post> findByCommunity_IdAndDeletedAtIsNull(Integer communityId, Pageable pageable);

    // 카테고리별 게시글 조회
    Page<Post> findByCategory_IdAndDeletedAtIsNull(Integer categoryId, Pageable pageable);

    // 유저별 게시글 조회
    Page<Post> findByUser_IdAndDeletedAtIsNull(Integer userId, Pageable pageable);

    // 게시글 검색(제목, 내용)
    @Query("""
                SELECT p
                FROM Post p
                WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   AND p.deletedAt IS NULL
            """)
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 커뮤니티 내 게시글 검색(제목, 내용)
    @Query("""
                SELECT p
                FROM Post p
                WHERE p.community.id = :communityId
                AND p.deletedAt IS NULL
                  AND (
                        LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                     OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    Page<Post> searchByCommunity(
            @Param("communityId") Integer communityId,
            @Param("keyword") String keyword,
            Pageable pageable);

    // 카테고리 내 게시글 검색(제목, 내용)
    @Query("""
                SELECT p
                FROM Post p
                WHERE p.category.id = :categoryId
                AND p.deletedAt IS NULL
                  AND (
                        LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                     OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
            """)
    Page<Post> searchByCategory(
            @Param("categoryId") Integer categoryId,
            @Param("keyword") String keyword,
            Pageable pageable);
}