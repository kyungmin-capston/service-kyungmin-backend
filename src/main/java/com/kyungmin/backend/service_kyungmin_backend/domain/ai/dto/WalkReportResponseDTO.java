package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "단일 산책 AI 리포트")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
// 산책 결과 화면에 필요한 산책·펫 정보, 코멘트, 생성 경로를 담는 API 응답입니다.
public class WalkReportResponseDTO {

	private Integer walkId;
	private Integer petId;
	private String petName;
	private String headline;
	private String summary;
	private List<String> tips;
	@Schema(description = "반려견 기준 산책 부담 레벨", example = "GOOD")
	private String level;
	@Schema(description = "예상 칼로리 소모량(kcal). 체중 정보가 없으면 null", example = "19")
	private Integer estimatedCaloriesKcal;
	private String source;
	private String disclaimer;
}
