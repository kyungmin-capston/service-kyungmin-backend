package com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "이미지 업로드 결과")
public record ImageUploadResponseDTO(
		@Schema(description = "버킷 이름") String bucket,
		@Schema(description = "객체 키 (경로 포함)") String objectKey,
		@Schema(description = "일정 기간 동안만 유효한 조회용 URL") String presignedUrl,
		@Schema(description = "저장 시 사용한 Content-Type") String contentType
) {
}
