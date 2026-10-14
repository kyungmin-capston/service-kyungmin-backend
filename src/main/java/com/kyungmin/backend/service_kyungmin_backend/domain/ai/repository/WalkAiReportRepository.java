package com.kyungmin.backend.service_kyungmin_backend.domain.ai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.kyungmin.backend.service_kyungmin_backend.domain.ai.entity.WalkAiReport;

// 산책별로 저장된 단일 리포트를 읽고 저장하는 저장소입니다.
public interface WalkAiReportRepository extends JpaRepository<WalkAiReport, Integer> {

	// API 변환에 필요한 산책·펫·소유자 관계를 함께 읽어 트랜잭션 밖 lazy 접근을 피합니다.
	@EntityGraph(attributePaths = { "walk", "walk.pet", "walk.pet.user" })
	Optional<WalkAiReport> findByWalkId(Integer walkId);
}
