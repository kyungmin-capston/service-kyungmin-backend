package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.QPost;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.QPostReaction;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.type.PostReactionType;

import jakarta.persistence.EntityManager;

public class PostRepositoryImpl implements PostCustomRepository {
    private final JPAQueryFactory queryFactory;
    private static final QPost post = QPost.post;

    public PostRepositoryImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public Page<Post> findPosts(
            Integer communityId,
            Integer categoryId,
            Integer userId,
            String searchValue,
            Pageable pageable) {
        return searchPosts(
                pageable,
                post.deletedAt.isNull(),
                communityIdEq(communityId),
                categoryIdEq(categoryId),
                userIdEq(userId),
                keywordContains(searchValue));
    }

    @Override
    public Page<Post> findPopularPostsWithReactionCount(LocalDateTime threeDaysAgo, Pageable pageable) {
        QPostReaction postReaction = QPostReaction.postReaction;

        NumberExpression<Integer> likeScore = new CaseBuilder()
                .when(postReaction.type.eq(PostReactionType.LIKE)).then(1)
                .otherwise(0)
                .sum();

        NumberExpression<Integer> dislikeScore = new CaseBuilder()
                .when(postReaction.type.eq(PostReactionType.DISLIKE)).then(1)
                .otherwise(0)
                .sum();

        NumberExpression<Integer> popularityScore = likeScore.subtract(dislikeScore);

        // Step 1: Get popular post IDs ordered by like-dislike score
        List<Integer> popularPostIds = queryFactory
                .select(post.id)
                .from(post)
                .leftJoin(postReaction).on(postReaction.post.id.eq(post.id))
                .where(
                    post.createdAt.gt(threeDaysAgo),
                    post.deletedAt.isNull()
                )
                .groupBy(post.id)
                .orderBy(popularityScore.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // Step 2: If no posts found, return empty page
        if (popularPostIds.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // Step 3: Fetch the actual Post entities
        List<Post> posts = queryFactory
                .selectFrom(post)
                .where(post.id.in(popularPostIds))
                .fetch();

        // Step 4: Sort by the order of popular post IDs to maintain ranking
        Map<Integer, Post> postMap = posts.stream()
                .collect(Collectors.toMap(Post::getId, p -> p));
        List<Post> orderedContent = popularPostIds.stream()
                .map(postMap::get)
                .collect(Collectors.toList());

        // Step 5: Get total count of posts matching the criteria
        long total = queryFactory
                .select(post.countDistinct())
                .from(post)
                .where(
                    post.createdAt.gt(threeDaysAgo),
                    post.deletedAt.isNull()
                )
                .fetchOne();

        return new PageImpl<>(orderedContent, pageable, total);
    }

    private Page<Post> searchPosts(Pageable pageable, BooleanExpression... conditions) {
        List<Post> content = queryFactory
                .selectFrom(post)
                .where(conditions)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        long total = queryFactory
                .select(post.count())
                .from(post)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }

    private BooleanExpression keywordContains(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        return post.title.containsIgnoreCase(keyword)
                .or(post.content.containsIgnoreCase(keyword));
    }

    private BooleanExpression communityIdEq(Integer communityId) {
        if (communityId == null) {
            return null;
        }
        return post.community.id.eq(communityId);
    }

    private BooleanExpression categoryIdEq(Integer categoryId) {
        if (categoryId == null) {
            return null;
        }
        return post.category.id.eq(categoryId);
    }

    private BooleanExpression userIdEq(Integer userId) {
        if (userId == null) {
            return null;
        }
        return post.user.id.eq(userId);
    }
}
