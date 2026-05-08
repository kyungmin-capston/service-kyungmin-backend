package com.kyungmin.backend.service_kyungmin_backend.domain.storage.service;

import java.io.InputStream;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.kyungmin.backend.service_kyungmin_backend.config.MinioProperties;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.ImageUploadResponseDTO;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MinioStorageService {

	private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
			"image/jpeg", "image/png", "image/gif", "image/webp"
	);

	/** 업로드 시 연/월 경로 분할 기준 (예: images/2026/05/...) */
	private static final ZoneId STORAGE_ZONE = ZoneId.of("Asia/Seoul");

	private final MinioClient minioClient;
	private final MinioProperties minioProperties;

	@PostConstruct
	void ensureBucketExists() {
		try {
			String bucket = minioProperties.getBucket();
			boolean exists = minioClient.bucketExists(
					BucketExistsArgs.builder().bucket(bucket).build());
			if (!exists) {
				minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
			}
		} catch (Exception e) {
			throw new IllegalStateException("MinIO 버킷을 준비하지 못했습니다: " + e.getMessage(), e);
		}
	}

	public ImageUploadResponseDTO uploadImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("파일이 비어 있습니다.");
		}
		String contentType = file.getContentType();
		if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
			throw new IllegalArgumentException("허용되지 않는 이미지 형식입니다. jpeg, png, gif, webp 만 가능합니다.");
		}

		String prefix = normalizePrefix(minioProperties.getObjectPrefix());
		// S3/MinIO에는 폴더 개념이 없음 — 키에 / 가 들어가면 콘솔에서 경로처럼 보일 뿐, 사전 생성 불필요
		String objectKey = prefix + yearMonthSegment(STORAGE_ZONE)
				+ UUID.randomUUID() + extensionFrom(file, contentType);

		try (InputStream in = file.getInputStream()) {
			minioClient.putObject(
					PutObjectArgs.builder()
							.bucket(minioProperties.getBucket())
							.object(objectKey)
							.stream(in, file.getSize(), -1)
							.contentType(contentType)
							.build());
		} catch (Exception e) {
			throw new IllegalStateException("MinIO 업로드에 실패했습니다: " + e.getMessage(), e);
		}

		String presignedUrl = buildPresignedGetUrl(objectKey);
		return new ImageUploadResponseDTO(
				minioProperties.getBucket(),
				objectKey,
				presignedUrl,
				contentType
		);
	}

	private String buildPresignedGetUrl(String objectKey) {
		try {
			return minioClient.getPresignedObjectUrl(
					GetPresignedObjectUrlArgs.builder()
							.method(Method.GET)
							.bucket(minioProperties.getBucket())
							.object(objectKey)
							.expiry(minioProperties.getPresignedUrlValidityDays(), TimeUnit.DAYS)
							.build());
		} catch (Exception e) {
			throw new IllegalStateException("Presigned URL 생성에 실패했습니다: " + e.getMessage(), e);
		}
	}

	private static String yearMonthSegment(ZoneId zoneId) {
		ZonedDateTime now = ZonedDateTime.now(zoneId);
		return String.format(Locale.ROOT, "%d/%02d/", now.getYear(), now.getMonthValue());
	}

	private static String normalizePrefix(String prefix) {
		if (prefix == null || prefix.isBlank()) {
			return "";
		}
		return prefix.endsWith("/") ? prefix : prefix + "/";
	}

	private static String extensionFrom(MultipartFile file, String contentType) {
		String original = file.getOriginalFilename();
		if (original != null && original.contains(".")) {
			String ext = original.substring(original.lastIndexOf('.'));
			if (ext.length() <= 8 && ext.matches("\\.[a-zA-Z0-9]+")) {
				return ext.toLowerCase(Locale.ROOT);
			}
		}
		return switch (contentType.toLowerCase(Locale.ROOT)) {
			case "image/jpeg" -> ".jpg";
			case "image/png" -> ".png";
			case "image/gif" -> ".gif";
			case "image/webp" -> ".webp";
			default -> "";
		};
	}
}
