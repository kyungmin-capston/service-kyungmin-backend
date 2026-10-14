package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;


public interface UserPetWalkRepository extends JpaRepository<UserPetWalk,Integer>{

   //반려견 산책 단건 조회
   Optional<UserPetWalk> findById(Integer id);
   //반려견 산책 목록 조회
   List<UserPetWalk> findByPetId(Integer petId);

      // 해당 펫의 날짜 범위 기록을 시간순으로 가져와 최근 평균 facts 계산에 사용합니다.
      List<UserPetWalk> findByPetIdAndWalkDateBetweenOrderByStartAtAsc(
         Integer petId, LocalDate from, LocalDate to);

      // 리포트 작성 전 owner 검증과 펫 정보 접근을 위해 필요한 관계를 한 쿼리로 로딩합니다.
      @Query("select w from UserPetWalk w join fetch w.pet p join fetch p.user where w.id = :walkId")
      Optional<UserPetWalk> findReportSourceById(@Param("walkId") Integer walkId);

    
}