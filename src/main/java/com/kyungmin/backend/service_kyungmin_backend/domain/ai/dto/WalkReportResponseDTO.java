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
