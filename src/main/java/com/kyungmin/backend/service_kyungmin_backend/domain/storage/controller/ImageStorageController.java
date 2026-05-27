package com.kyungmin.backend.service_kyungmin_backend.domain.storage.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.ImageUploadResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.StoredObjectDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.service.MinioStorageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@Tag(name = "Image storage", description = "MinIO 이미지 업로드·조회·삭제")
public class ImageStorageController {

	private final MinioStorageService minioStorageService;

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "이미지 업로드", description = "multipart 파일을 MinIO 버킷에 저장하고 objectKey를 반환합니다.")
	public ImageUploadResponseDTO upload(@RequestPart("file") MultipartFile file) {
		return minioStorageService.uploadImage(file);
	}

	@DeleteMapping
	@Operation(summary = "이미지 삭제", description = "MinIO 버킷에서 objectKey에 해당하는 파일을 삭제합니다.")
	public ResponseEntity<Void> delete(@RequestParam String objectKey) {
		minioStorageService.deleteObject(objectKey);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/view")
	@Operation(summary = "이미지 조회", description = "MinIO objectKey로 저장된 이미지를 스트리밍합니다.")
	public ResponseEntity<InputStreamResource> view(@RequestParam String objectKey) {
		StoredObjectDTO stored = minioStorageService.openObject(objectKey);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(stored.contentType()))
				.cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
				.body(new InputStreamResource(stored.stream()));
	}
}
