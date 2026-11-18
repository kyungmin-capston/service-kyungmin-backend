package com.kyungmin.backend.service_kyungmin_backend.domain.ai.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.DogBreed;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.DogBreedRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dog-breeds")
@Tag(name = "Dog Breed", description = "견종 API")
public class DogBreedController {

    private final DogBreedRepository dogBreedRepository;

    @GetMapping
    @Operation(summary = "견종 목록 조회", description = "반려동물 등록 및 수정에 사용할 견종 목록을 조회합니다.")
    public List<String> getBreeds() {
        return dogBreedRepository.findAll(Sort.by(Sort.Direction.ASC, "canonicalName"))
                .stream()
                .map(DogBreed::getCanonicalName)
                .toList();
    }
}
