package com.kyungmin.backend.service_kyungmin_backend.domain.community.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunityDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.dto.CommunitySearchDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberRankEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.MemberStatusEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.enums.SortTypeEnum;
import com.kyungmin.backend.service_kyungmin_backend.domain.post.entity.Post;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunity;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunityLike;
import com.kyungmin.backend.service_kyungmin_backend.domain.community.entity.QCommunityMember;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.ExpressionUtils;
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
        QCommunity community = QCommunity.community;
        QCommunityLike communityLike = QCommunityLike.communityLike;
        QCommunityMember communityMember = QCommunityMember.communityMember;

        @Override
        public Page<CommunitySearchDTO> searchCommunities(
                        Integer userId,
                        Integer regionId,
                        Integer regionDetailId,
                        String keyword,
                        SortTypeEnum sortType,
                        Pageable pageable) {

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
                                                likeCount(community),
                                                // 멤버 수
                                                memberCount(community),
                                                // 내가 좋아요 눌렀는지
                                                isLikedByUser(userId),
                                                community.imgURL,
                                                community.imageCrop))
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

        // 좋아요 여부
        private BooleanExpression isLikedByUser(Integer userId) {
                if (userId == null) {
                        return Expressions.FALSE;
                }

                return JPAExpressions
                                .selectOne()
                                .from(communityLike)
                                .where(
                                                communityLike.community.id.eq(community.id),
                                                communityLike.user.id.eq(userId))
                                .exists();
        }

        // 좋아요 카운트
        private Expression<Long> likeCount(QCommunity community) {

                return JPAExpressions
                                .select(communityLike.count())
                                .from(communityLike)
                                .where(communityLike.community.id.eq(community.id));
        }

        // 멤버 카운트
        private Expression<Long> memberCount(QCommunity community) {

                return JPAExpressions
                                .select(communityMember.count())
                                .from(communityMember)
                                .where(communityMember.community.id.eq(community.id),
                                                communityMember.status.eq(MemberStatusEnum.APPROVED));
        }

        // 가입여부
        private Expression<Boolean> isJoinedByUser(Integer userId) {

                if (userId == null) {
                        return Expressions.constant(false);
                }

                return JPAExpressions
                                .selectOne()
                                .from(communityMember)
                                .where(
                                                communityMember.community.id.eq(community.id),
                                                communityMember.user.id.eq(userId),
                                                communityMember.status.eq(MemberStatusEnum.APPROVED))
                                .exists();
        }

        /**
         * 이 모임(community.id) 안에서만 판별 — 타 모임과 무관.
         * 승인된 소유자가 이 모임 생성자가 아니면 이미 소유권 이전이 있었음.
         */
        private Expression<Boolean> ownershipTransferred() {
                return Expressions.asBoolean(
                                JPAExpressions.selectOne()
                                                .from(communityMember)
                                                .where(
                                                                communityMember.community.id.eq(community.id),
                                                                communityMember.rank.eq(MemberRankEnum.OWNER),
                                                                communityMember.status.eq(MemberStatusEnum.APPROVED),
                                                                community.creator.isNotNull(),
                                                                communityMember.user.id.ne(community.creator.id))
                                                .exists());
        }

        private Expression<MemberRankEnum> myRank(Integer userId) {

                if (userId == null) {
                        return Expressions.nullExpression(MemberRankEnum.class);
                }

                return JPAExpressions
                                .select(communityMember.rank)
                                .from(communityMember)
                                .where(
                                                communityMember.community.id.eq(community.id),
                                                communityMember.user.id.eq(userId),
                                                communityMember.status.eq(MemberStatusEnum.APPROVED));
        }

        // 정렬 로직
        private OrderSpecifier<?> applySort(SortTypeEnum sortType, QCommunity community) {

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
                                                        .select(communityLike.count())
                                                        .from(communityLike)
                                                        .where(communityLike.community.id
                                                                        .eq(community.id)));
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

        @Override
        public CommunityDetailDTO getCommunity(Integer userId, Integer communityId) {

                return queryFactory
                                .select(Projections.fields(
                                                CommunityDetailDTO.class,

                                                community.id,

                                                community.communityName,

                                                community.region.id.as("regionId"),

                                                community.regionDetail.id.as("regionDetailId"),

                                                community.simpleIntroduce,

                                                community.introduce,

                                                ExpressionUtils.as(
                                                                likeCount(community),
                                                                "likeCount"),

                                                ExpressionUtils.as(
                                                                memberCount(community),
                                                                "memberCount"),

                                                ExpressionUtils.as(
                                                                isLikedByUser(userId),
                                                                "liked"),

                                                community.imgURL,

                                                community.imageCrop.as("imageCrop"),

                                                ExpressionUtils.as(
                                                                isJoinedByUser(userId),
                                                                "joined"),

                                                ExpressionUtils.as(
                                                                myRank(userId),
                                                                "myRank"),

                                                ExpressionUtils.as(
                                                                ownershipTransferred(),
                                                                "ownershipTransferred")))
                                .from(community)
                                .where(
                                                community.id.eq(communityId),
                                                community.deletedAt.isNull())
                                .fetchOne();
        }
}