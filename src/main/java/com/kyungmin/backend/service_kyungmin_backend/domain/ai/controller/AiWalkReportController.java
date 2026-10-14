package com.kyungmin.backend.service_kyungmin_backend.domain.ai.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.WalkReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/walk-report")
// 산책 리포트 생성 요청과 기존 리포트 조회 요청을 서비스로 전달합니다.
public class AiWalkReportController {

    private final WalkReportService walkReportService;

    // userId와 walkId를 검증한 뒤 리포트를 생성하거나 저장된 리포트를 반환합니다.
    @PostMapping
    public ResponseEntity<?> createOrGet(@Valid @RequestBody WalkReportRequestDTO request) {
        try {
            return ResponseEntity.ok(walkReportService.getOrCreate(request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    // 이미 저장된 결과만 조회합니다. 아직 생성 전이면 본문 없는 204 응답을 반환합니다.
    @GetMapping("/{walkId}")
    public ResponseEntity<?> getExisting(
            @PathVariable Integer walkId,
            @RequestParam @NotNull Integer userId) {
        try {
            return walkReportService.findExisting(walkId, userId)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }
}