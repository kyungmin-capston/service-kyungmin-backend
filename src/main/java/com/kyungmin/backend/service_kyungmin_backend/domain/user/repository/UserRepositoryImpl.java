package com.kyungmin.backend.service_kyungmin_backend.domain.user.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.QUser;
import com.kyungmin.backend.service_kyungmin_backend.domain.user.entity.User;

import jakarta.persistence.EntityManager;

public class UserRepositoryImpl implements UserCustomRepository {
    private final JPAQueryFactory queryFactory;
    private static final QUser user = QUser.user;

    public UserRepositoryImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public Page<User> findUsers(
            String userName,
            String userNickname,
            String userEmail,
            String region,
            String regionDetail,
            String searchValue,
            Pageable pageable
    ) {
        return searchUsers(
                pageable,
                user.deletedAt.isNull(),
                userNameEq(userName),
                userNicknameEq(userNickname),
                userEmailEq(userEmail),
                regionEq(region),
                regionDetailEq(regionDetail),
                keywordContains(searchValue)
        );
    }

    private Page<User> searchUsers(Pageable pageable, BooleanExpression... conditions) {
        List<User> content = queryFactory
                .selectFrom(user)
                .where(conditions)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(user.count())
                .from(user)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    private BooleanExpression keywordContains(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return user.userName.containsIgnoreCase(keyword)
                .or(user.userNickname.containsIgnoreCase(keyword))
                .or(user.userEmail.containsIgnoreCase(keyword));
    }

    private BooleanExpression userNameEq(String userName) {
        if (userName == null || userName.isBlank()) {
            return null;
        }
        return user.userName.eq(userName);
    }

    private BooleanExpression userNicknameEq(String userNickname) {
        if (userNickname == null || userNickname.isBlank()) {
            return null;
        }
        return user.userNickname.eq(userNickname);
    }

    private BooleanExpression userEmailEq(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            return null;
        }
        return user.userEmail.eq(userEmail);
    }

    private BooleanExpression regionEq(String region) {
        if (region == null || region.isBlank()) {
            return null;
        }
        return user.region.eq(region);
    }

    private BooleanExpression regionDetailEq(String regionDetail) {
        if (regionDetail == null || regionDetail.isBlank()) {
            return null;
        }
        return user.regionDetail.eq(regionDetail);
    }
}

