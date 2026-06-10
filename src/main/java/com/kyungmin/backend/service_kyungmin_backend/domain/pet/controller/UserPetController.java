package com.kyungmin.backend.service_kyungmin_backend.domain.pet.controller;

import java.util.List;


import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetUpdateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetMyListDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pets")
@Tag(name = "UserPet", description = "반려동물 API")
public class UserPetController {

    private final UserPetService userPetService;
    // 반려동물 단건 조회
    @GetMapping("/{petId}")
    @Operation(summary = "반려동물 단건 조회", description = "반려동물 단건을 조회합니다.")
    public UserPetDTO getPet(@PathVariable("petId") Integer petId) {
        return userPetService.getPetDetail(petId);
    }
    // 반려동물 등록
    @PostMapping
    @Operation(summary = "반려동물 등록", description = "반려동물을 등록합니다.")
    public UserPetDTO createPet(@RequestBody UserPetCreateDTO dto) {
        return userPetService.createPet(dto);
    }

    // 반려동물 수정
    @PutMapping("/{petId}")
    @Operation(summary = "반려동물 수정", description = "반려동물을 수정합니다.")
    public UserPetDTO updatePet(
            @PathVariable("petId") Integer petId,
            @RequestBody UserPetUpdateDTO dto) {
        return userPetService.updatePet(petId, dto);
    }

    // 반려동물 삭제 (soft delete)
    @DeleteMapping("/{petId}")
    @Operation(summary = "반려동물 삭제", description = "반려동물을 삭제합니다.")
    public void deletePet(@PathVariable("petId") Integer petId) {
        userPetService.deletePet(petId);
    }

    // 내 반려동물 목록
    @GetMapping("/user/{userId}")
    @Operation(summary = "내 반려동물 목록", description = "나의 반려동물 목록을 조회합니다.")
    public List<UserPetMyListDTO> getMyPets(@PathVariable("userId") Integer userId) {
        return userPetService.getMyPets(userId);
    }
}