package com.kyungmin.backend.service_kyungmin_backend.domain.post.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.QPost;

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
