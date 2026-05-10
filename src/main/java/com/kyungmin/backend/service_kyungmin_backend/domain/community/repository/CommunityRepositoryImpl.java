package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchConditionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunityLike;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.JPQLQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import static com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity.community;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CommunityRepositoryImpl implements CommunityRepositoryCustom {

    private final JPAQueryFactory queryFactory;
    private final QCommunityLike communityLike = QCommunityLike.communityLike;

    @Override
    public Page<CommunitySearchDTO> search(CommunitySearchConditionDTO cond, Pageable pageable) {

        JPQLQuery<Long> likeCountExpr = JPAExpressions
                .select(communityLike.count())
                .from(communityLike)
                .where(communityLike.community.id.eq(community.id));
        BooleanExpression isLikedExpr = cond.getMemberId() != null
                ? JPAExpressions
                        .selectOne()
                        .from(communityLike)
                        .where(
                                communityLike.community.id.eq(community.id),
                                communityLike.user.id.eq(cond.getMemberId()))
                        .exists()
                : Expressions.FALSE;
        List<CommunitySearchDTO> content = queryFactory
                .select(Projections.constructor(CommunitySearchDTO.class,
                        community.id,
                        community.communityName,
                        community.region.id,
                        community.regionDetail.id,
                        community.simpleIntroduce,
                        community.introduce,
                        likeCountExpr,
                        new CaseBuilder()
                                .when(isLikedExpr).then(Boolean.TRUE)
                                .otherwise(Boolean.FALSE)))

                .from(community)
                .where(
                        deletedAtIsNull(community),
                        regionEq(cond.getRegionId()),
                        regionDetailEq(cond.getRegionDetailId()),
                        keywordContains(cond.getKeyword()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(community.createdAt.desc()) // 기본 정렬
                .fetch();

        Long total = queryFactory
                .select(community.count())
                .from(community)
                .where(
                        deletedAtIsNull(community),
                        regionEq(cond.getRegionId()),
                        regionDetailEq(cond.getRegionDetailId()),
                        keywordContains(cond.getKeyword()))
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }

    // -------- 조건 메서드 --------

    private BooleanExpression deletedAtIsNull(QCommunity community) {
        return community.deletedAt.isNull();
    }

    private BooleanExpression regionEq(Integer regionId) {
        return regionId != null ? community.region.id.eq(regionId) : null;
    }

    private BooleanExpression regionDetailEq(Integer regionDetailId) {
        return regionDetailId != null ? community.regionDetail.id.eq(regionDetailId) : null;
    }

    private BooleanExpression keywordContains(String keyword) {
        return keyword != null ? community.communityName.containsIgnoreCase(keyword) : null;
    }

}