package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;

public interface UserPetWalkCustomRepository {
    // 리포트 작성에 필요한 산책·펫 정보를 한 쿼리로 로딩합니다.
    Optional<UserPetWalk> findReportSourceById(Integer walkId);

    // 특정 펫의 하루 산책을 시작 시각순으로 조회하며 펫 정보를 함께 로딩합니다.
    List<UserPetWalk> findByPetIdAndWalkDateOrderByStartAtAsc(Integer petId, LocalDate walkDate);
}
