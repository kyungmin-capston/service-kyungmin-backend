package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;


/** 반려견 산책 기록의 단건, 반려견별 목록 및 월 범위 조회를 제공한다. */
public interface UserPetWalkRepository extends JpaRepository<UserPetWalk, Integer>, UserPetWalkCustomRepository {

    Optional<UserPetWalk> findById(Integer id);

    List<UserPetWalk> findByPetId(Integer petId);

    /** 지정한 반려견의 산책을 날짜와 시작 시각 순으로 조회한다. */
    List<UserPetWalk> findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
            Integer petId, LocalDate startDate, LocalDate endDate);

    // 해당 펫의 날짜 범위 기록을 시간순으로 가져와 최근 평균 facts 계산에 사용합니다.
    List<UserPetWalk> findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
            Integer petId, LocalDate from, LocalDate to);
}
