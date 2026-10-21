package com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.DogBreed;

public interface DogBreedRepository extends JpaRepository<DogBreed, String> {
}