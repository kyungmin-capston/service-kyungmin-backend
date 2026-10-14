package com.kyungmin.backend.service_kyungmin_backend.domain.ai.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.WalkReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/walk-report")
@Tag(name = "Walk Report", description = "산책 리포트 API")
// 산책 리포트 생성 요청과 기존 리포트 조회 요청을 서비스로 전달합니다.
public class AiWalkReportController {

    private final WalkReportService walkReportService;

    // walkId로 산책 데이터를 찾아 리포트를 생성하거나 저장된 리포트를 반환합니다.
    @PostMapping
    @Operation (summary = "산책 리포트 생성/조회", description = "walkId로 산책 데이터를 찾아 리포트를 생성하거나 저장된 리포트를 반환합니다.")
    public ResponseEntity<?> createOrGet(@Valid @RequestBody WalkReportRequestDTO request) {
        try {
            return ResponseEntity.ok(walkReportService.getOrCreate(request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    // 이미 저장된 결과만 조회합니다. 아직 생성 전이면 본문 없는 204 응답을 반환합니다.
    @GetMapping("/{walkId}")
    @Operation (summary = "저장된 산책 리포트 조회", description = "이미 저장된 산책 리포트를 조회합니다. 아직 생성 전이면 204 응답을 반환합니다.")
    public ResponseEntity<?> getExisting(@PathVariable Integer walkId) {
        try {
            return walkReportService.findExisting(walkId)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }
}