package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.CommunitySortType;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunityLike;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class CommunityQueryRepositoryImpl implements CommunityQueryRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<CommunitySearchDTO> searchCommunities(
            Integer userId,
            Integer regionId,
            Integer regionDetailId,
            String keyword,
            CommunitySortType sortType,
            Pageable pageable) {

        QCommunity community = QCommunity.community;
        QCommunityLike communityLike = QCommunityLike.communityLike;

        List<CommunitySearchDTO> content = queryFactory
                .select(Projections.constructor(
                        CommunitySearchDTO.class,
                        community.id,
                        community.communityName,
                        community.region.id,
                        community.regionDetail.id,
                        community.simpleIntroduce,
                        community.introduce,
                        // 좋아요 개수 (서브쿼리)
                        JPAExpressions
                                .select(QCommunityLike.communityLike.count())
                                .from(QCommunityLike.communityLike)
                                .where(QCommunityLike.communityLike.community.id.eq(community.id)),

                        // 내가 좋아요 눌렀는지
                        isLikedByUser(userId)))
                .from(community)
                .where(
                        deletedAtIsNull(community),
                        regionEq(community, regionId),
                        regionDetailEq(community, regionDetailId),
                        keywordContains(community, keyword))
                .orderBy(applySort(sortType, community))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(community.count())
                .from(community)
                .where(
                        deletedAtIsNull(community),
                        regionEq(community, regionId),
                        regionDetailEq(community, regionDetailId),
                        keywordContains(community, keyword))
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }

    // =========================
    // IS LIKED BY USER
    // =========================
    private BooleanExpression isLikedByUser(Integer userId) {
        if (userId == null) {
            return Expressions.FALSE;
        }

        QCommunityLike like = QCommunityLike.communityLike;

        return JPAExpressions
                .selectOne()
                .from(like)
                .where(
                        like.community.id.eq(QCommunity.community.id),
                        like.user.id.eq(userId))
                .exists();
    }

    // =========================
    // SORT LOGIC
    // =========================
    private OrderSpecifier<?> applySort(CommunitySortType sortType, QCommunity community) {

        if (sortType == null) {
            return community.createdAt.desc();
        }

        return switch (sortType) {
            case LATEST -> community.createdAt.desc();
            case OLDEST -> community.createdAt.asc();

            // 좋아요 많은 순 (서브쿼리 정렬)
            case MOST_LIKED -> new OrderSpecifier<Long>(
                    com.querydsl.core.types.Order.DESC,
                    JPAExpressions
                            .select(QCommunityLike.communityLike.count())
                            .from(QCommunityLike.communityLike)
                            .where(QCommunityLike.communityLike.community.id.eq(community.id)));
        };
    }

    // =========================
    // CONDITIONS
    // =========================
    private BooleanExpression deletedAtIsNull(QCommunity community) {
        return community.deletedAt.isNull();
    }

    private BooleanExpression regionEq(QCommunity community, Integer regionId) {
        return regionId != null ? community.region.id.eq(regionId) : null;
    }

    private BooleanExpression regionDetailEq(QCommunity community, Integer regionDetailId) {
        return regionDetailId != null ? community.regionDetail.id.eq(regionDetailId) : null;
    }

    private BooleanExpression keywordContains(QCommunity community, String keyword) {
        return (keyword != null && !keyword.isBlank())
                ? community.communityName.containsIgnoreCase(keyword)
                : null;
    }
}