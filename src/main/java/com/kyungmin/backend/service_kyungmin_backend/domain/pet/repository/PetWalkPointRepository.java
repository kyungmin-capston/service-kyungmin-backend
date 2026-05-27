package com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.entity.PetWalkPoint;

public interface PetWalkPointRepository extends JpaRepository<PetWalkPoint, Long> {
}
