package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.UserPet;

public interface UserPetRepository extends JpaRepository<UserPet, Integer> {
    //유저의 펫 조회
    List<UserPet> findByUserIdAndDeletedAtIsNull(Integer userId);
    //반려동물 단건 조회
    Optional<UserPet> findByIdAndDeletedAtIsNull(Integer petId);
    
}