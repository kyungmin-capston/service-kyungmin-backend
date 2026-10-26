package com.kyungmin.backend.service_kyungmin_backend.domain.ai.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
	private String level;
	private String source;
	private String disclaimer;
}
