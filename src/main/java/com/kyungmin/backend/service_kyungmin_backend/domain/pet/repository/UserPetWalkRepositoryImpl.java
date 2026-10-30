package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.QUserPetWalk;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;

import jakarta.persistence.EntityManager;

public class UserPetWalkRepositoryImpl implements UserPetWalkCustomRepository {
    private final JPAQueryFactory queryFactory;
    private static final QUserPetWalk userPetWalk = QUserPetWalk.userPetWalk;

    public UserPetWalkRepositoryImpl(EntityManager entityManager) {
        this.queryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public Optional<UserPetWalk> findReportSourceById(Integer walkId) {
        return Optional.ofNullable(queryFactory
                .selectFrom(userPetWalk)
                .join(userPetWalk.pet).fetchJoin()
                .where(userPetWalk.id.eq(walkId))
                .fetchOne());
    }

    @Override
    public List<UserPetWalk> findByPetIdAndWalkDateOrderByStartAtAsc(Integer petId, LocalDate walkDate) {
        return queryFactory
                .selectFrom(userPetWalk)
                .join(userPetWalk.pet).fetchJoin()
                .where(
                        userPetWalk.pet.id.eq(petId),
                        userPetWalk.walkDate.eq(walkDate))
                .orderBy(userPetWalk.startAt.asc())
                .fetch();
    }
}
