package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.Community;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import static com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity.community;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CommunityRepositoryImpl implements CommunityRepositoryCustom {

    private final JPAQueryFactory queryFactory;
    // private final QCommunity community;
    @Override
    public Page<Community> search(CommunitySearchDTO cond, Pageable pageable) {

        // QCommunity community = QCommunity.community;

        List<Community> content = queryFactory
                .selectFrom(community)
                .where(
                        deletedAtIsNull(community),
                        regionEq(cond.getRegionId()),
                        regionDetailEq(cond.getRegionDetailId()),
                        keywordContains(cond.getSearchValue()))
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
                        keywordContains(cond.getSearchValue()))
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