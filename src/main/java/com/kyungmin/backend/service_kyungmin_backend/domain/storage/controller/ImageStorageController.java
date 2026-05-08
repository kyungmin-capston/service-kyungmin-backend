package com.kyungmin.backend.service_kyungmin_backend.domain.storage.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.ImageUploadResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.service.MinioStorageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@Tag(name = "Image storage", description = "MinIO 이미지 업로드")
public class ImageStorageController {

	private final MinioStorageService minioStorageService;

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "이미지 업로드", description = "multipart 파일을 MinIO 버킷에 저장하고 조회용 presigned URL을 반환합니다.")
	public ImageUploadResponseDTO upload(@RequestPart("file") MultipartFile file) {
		return minioStorageService.uploadImage(file);
	}
}
