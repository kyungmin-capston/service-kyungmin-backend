package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPetWalk;


public interface UserPetWalkRepository extends JpaRepository<UserPetWalk,Integer>{

   //반려견 산책 단건 조회
   Optional<UserPetWalk> findById(Integer id);
   //반려견 산책 목록 조회
   List<UserPetWalk> findByPetId(Integer petId);
   //반려견 월별 산책 목록 조회
   List<UserPetWalk> findByPetIdAndWalkDateBetweenOrderByWalkDateAscStartAtAsc(
           Integer petId, LocalDate startDate, LocalDate endDate);

    
}
