package com.kyungmin.backend.service_kyungmin_backend.domain.pet.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkPointDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSavePointRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.PetWalkSummaryResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.dto.UserPetWalkDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.service.UserPetWalkService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pet-walks")
@Tag(name = "UserPetWalk", description = "반려견 산책 기록 API")
public class UserPetWalkController {

    private final UserPetWalkService userPetWalkService;

    @PostMapping
    @Operation(summary = "산책 기록 생성", description = "산책 세션을 생성합니다.")
    public UserPetWalkDTO createWalk(@RequestBody UserPetWalkCreateDTO dto) {
        return userPetWalkService.createWalk(dto);
    }

    @PostMapping("/{walkId}/points")
    @Operation(summary = "산책 포인트 저장", description = "산책 경로 포인트를 저장합니다.")
    public PetWalkPointDTO savePoint(
            @PathVariable("walkId") Integer walkId,
            @RequestBody PetWalkSavePointRequestDTO dto) {
        return userPetWalkService.savePoint(walkId, dto);
    }

    @GetMapping("/{walkId}")
    @Operation(summary = "산책 상세 조회", description = "산책 기록과 포인트 목록을 조회합니다.")
    public PetWalkResponseDTO getWalk(@PathVariable("walkId") Integer walkId) {
        return userPetWalkService.getWalk(walkId);
    }

    @GetMapping("/pet/{petId}")
    @Operation(summary = "반려견 산책 목록", description = "특정 반려견의 산책 기록 목록을 조회합니다.")
    public List<UserPetWalkDTO> getWalksByPetId(@PathVariable("petId") Integer petId) {
        return userPetWalkService.getWalksByPetId(petId);
    }

    @GetMapping("/pet/{petId}/summary")
    @Operation(summary = "반려견 월별 산책 종합 기록", description = "특정 반려견의 월별 합계와 일별 산책 통계를 조회합니다.")
    public PetWalkSummaryResponseDTO getWalkSummary(
            @PathVariable("petId") Integer petId,
            @RequestParam("year") int year,
            @RequestParam("month") int month) {
        if (year < 1 || year > 999_999_999 || month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 연도 또는 월입니다.");
        }
        return userPetWalkService.getWalkSummary(petId, year, month);
    }
}
