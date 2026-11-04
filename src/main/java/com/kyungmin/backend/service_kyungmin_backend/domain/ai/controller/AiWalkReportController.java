package com.kyungmin.backend.service_kyungmin_backend.domain.ai.controller;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.DailyWalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.DailyWalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.FlexibleLocalDateTimeDeserializer;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportRequestDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto.WalkReportResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.service.WalkReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "산책 AI 리포트",
                    content = @Content(schema = @Schema(implementation = WalkReportResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "요청 또는 산책 데이터 오류")
    })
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
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "저장된 산책 AI 리포트",
                    content = @Content(schema = @Schema(implementation = WalkReportResponseDTO.class))),
            @ApiResponse(responseCode = "204", description = "저장된 리포트가 없습니다"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청")
    })
    public ResponseEntity<?> getExisting(@PathVariable Integer walkId) {
        try {
            return walkReportService.findExisting(walkId)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @PostMapping("/daily")
    @Operation(summary = "하루 산책 통합 리포트 생성/조회", description = "date에 yyyy-MM-dd 형식의 날짜를 입력하면 해당 날짜의 산책 목록, 산책별 리포트, 하루 통합 AI 리포트를 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "하루 산책 통합 리포트",
                    content = @Content(schema = @Schema(implementation = DailyWalkReportResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "요청 날짜 또는 산책 데이터 오류")
    })
    public ResponseEntity<?> createDailyReport(@Valid @RequestBody DailyWalkReportRequestDTO request) {
        try {
            DailyWalkReportResponseDTO response = walkReportService.getOrCreateDailyReport(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @GetMapping("/daily")
    @Operation(summary = "하루 산책 목록 조회", description = "지정한 날짜의 산책 목록만 조회합니다. 리포트는 생성하지 않습니다.")
    public ResponseEntity<?> getDailyWalks(
            @RequestParam Integer petId,
            @Parameter(description = "yyyy-MM-dd 형식의 날짜", example = "2026-10-28")
            @RequestParam("date") String date) {
        try {
            LocalDateTime parsedDate = FlexibleLocalDateTimeDeserializer.parse(date);
            return ResponseEntity.ok(walkReportService.getDailyWalks(petId, parsedDate));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }
}