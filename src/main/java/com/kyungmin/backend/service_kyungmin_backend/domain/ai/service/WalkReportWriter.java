package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import com.kyungmin.backend.service_kyungmin_backend.common.util.DateTimeConverter;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;
import com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository.WalkAiReportRepository;
import com.kyungmin.backend.service_kyungmin_backend.domain.pet.repository.UserPetWalkRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
// AI 호출이 끝난 뒤 실행되는 짧은 트랜잭션 경계입니다.
public class WalkReportWriter {

    private final WalkAiReportRepository reportRepository;
    private final UserPetWalkRepository walkRepository;

    // walk_id unique 제약을 기준으로 새 리포트를 만들거나 기존 RULE 결과를 AI 결과로 갱신합니다.
    @Transactional
    public WalkAiReport upsert(Integer walkId, WalkReportService.ReportContent content,
            String level, String source, String model) {
        WalkAiReport report = reportRepository.findByWalkId(walkId).orElseGet(() -> {
            WalkAiReport created = new WalkAiReport();
            created.setWalk(walkRepository.getReferenceById(walkId));
            return created;
        });
        report.setHeadline(content.headline());
        report.setSummary(content.summary());
        report.setTips(content.encodedTips());
        report.setLevel(level);
        report.setSource(source);
        report.setModel(model);
        report.setCreatedAt(DateTimeConverter.now());
        return reportRepository.saveAndFlush(report);
    }

    // 기존 RULE 리포트 문구만 최신 facts로 다시 만들며, AI 재시도 기준 시각은 보존합니다.
    @Transactional
    public WalkAiReport refreshRule(Integer walkId, WalkReportService.ReportContent content, String level) {
        WalkAiReport report = reportRepository.findByWalkId(walkId)
                .orElseThrow(() -> new IllegalArgumentException("Walk report not found"));
        if (!"RULE".equals(report.getSource())) {
            return report;
        }
        report.setHeadline(content.headline());
        report.setSummary(content.summary());
        report.setTips(content.encodedTips());
        report.setLevel(level);
        return reportRepository.saveAndFlush(report);
    }

    // RULE 결과의 마지막 재시도 시각을 기록해 실패 직후 반복 호출을 막습니다.
    @Transactional
    public void markRetryAttempt(Integer walkId) {
        reportRepository.findByWalkId(walkId).ifPresent(report -> {
            report.setCreatedAt(DateTimeConverter.now());
            reportRepository.save(report);
        });
    }
}