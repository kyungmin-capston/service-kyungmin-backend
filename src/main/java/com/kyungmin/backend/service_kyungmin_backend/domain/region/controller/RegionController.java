package com.kyungmin.backend.service_kyungmin_backend.domain.region.controller;

import java.util.List;

import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;

import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDetailCreateDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.dto.RegionDetailDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.region.service.RegionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/regions")
@Tag(name = "Region", description = "지역 API")
public class RegionController {
    private final RegionService regionService;

    @Operation(summary = "지역 생성", description = "새로운 지역을 생성합니다.")
    @PostMapping
    public RegionDTO createRegion(
            @RequestBody RegionCreateDTO request) {
        return regionService.createRegion(request);
    }

    @Operation(summary = "지역 전체 조회", description = "모든 지역을 조회합니다.")
    @GetMapping
    public List<RegionDTO> getAllRegions() {
        return regionService.getAllRegions();
    }

    @Operation(summary = "지역 수정", description = "지역 이름을 수정합니다.")
    @PutMapping("/{regionId}")
    public RegionDTO updateRegion(
            @Parameter(description = "수정할 지역의 ID", example = "1") 
            @PathVariable("regionId") Integer regionId,
            @RequestBody RegionCreateDTO request) {
        return regionService.updateRegion(regionId, request.getRegionName());
    }

    // 지역 삭제
    @Operation(summary = "지역 삭제", description = "지역을 삭제합니다.")
    @DeleteMapping("/{regionId}")
    public void deleteRegion(
        @Parameter(description = "삭제할 지역의 ID", example = "1")
        @PathVariable("regionId") Integer regionId) {
        regionService.deleteRegion(regionId);
    }

    // 상세지역 생성
    @Operation(summary = "상세 지역 생성", description = "특정 지역에 상세 지역을 생성합니다.")
    @PostMapping("/{regionId}/details")
    public RegionDetailDTO createRegionDetail(@Parameter(description = "지역 ID", example = "1")
                                             @PathVariable("regionId") Integer regionId,
                                             @RequestBody RegionDetailCreateDTO request) {
        return regionService.createRegionDetail(regionId, request.getRegionDetailName());
    }

    // 상세지역 수정
    @Operation(summary = "상세 지역 수정", description = "상세 지역 이름을 수정합니다.")
    @PutMapping("/details/{regionDetailId}")
    public RegionDetailDTO updateRegionDetail(@Parameter(description = "수정할 상세 지역의 ID", example = "1")
                                             @PathVariable("regionDetailId") Integer regionDetailId,
                                             @RequestBody RegionDetailCreateDTO request) {
        return regionService.updateRegionDetail(regionDetailId, request.getRegionDetailName());
    }

    // 상세지역 삭제
    @Operation(summary = "상세 지역 삭제", description = "상세 지역을 삭제합니다.")
    @DeleteMapping("/details/{regionDetailId}")
    public void deleteRegionDetail(@Parameter(description = "삭제할 상세 지역의 ID", example = "1")
                                   @PathVariable("regionDetailId") Integer regionDetailId) {
        regionService.deleteRegionDetail(regionDetailId);
    }

    // 지역 ID로 상세지역 조회
    @Operation(summary = "지역 ID로 상세 지역 조회", description = "특정 지역의 상세 지역을 조회합니다.")
    @GetMapping("/{regionId}/details")
    public List<RegionDetailDTO> getRegionDetails(@Parameter(description = "지역 ID", example = "1")
                                                 @PathVariable("regionId") Integer regionId) {
        return regionService.getAllRegionDetails(regionId);
    }
}