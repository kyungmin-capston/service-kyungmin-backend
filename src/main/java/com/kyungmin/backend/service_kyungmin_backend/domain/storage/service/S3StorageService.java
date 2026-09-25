package com.kyungmin.backend.service_kyungmin_backend.domain.storage.service;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.kyungmin.backend.service_kyungmin_backend.config.S3Properties;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.ImageUploadResponseDTO;
import com.kyungmin.backend.service_kyungmin_backend.domain.storage.dto.StoredObjectDTO;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Service
@RequiredArgsConstructor
public class S3StorageService {

	private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
			"image/jpeg", "image/png", "image/gif", "image/webp"
	);

	/** 업로드 시 연/월 경로 분할 기준 (예: images/2026/05/...) */
	private static final ZoneId STORAGE_ZONE = ZoneId.of("Asia/Seoul");

	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final S3Properties s3Properties;

	/** 버킷은 Terraform(infra/storage.tf)이 만든다. 기동 시 접근 가능한지만 확인해서 설정 오류를 바로 드러낸다. */
	@PostConstruct
	void verifyBucketAccessible() {
		String bucket = s3Properties.getBucket();
		if (bucket == null || bucket.isBlank()) {
			throw new IllegalStateException("s3.bucket 설정이 비어 있습니다.");
		}
		try {
			s3Client.headBucket(b -> b.bucket(bucket));
		} catch (Exception e) {
			throw new IllegalStateException("S3 버킷에 접근할 수 없습니다(" + bucket + "): " + e.getMessage(), e);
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

		String prefix = normalizePrefix(s3Properties.getObjectPrefix());
		// S3에는 폴더 개념이 없음 — 키에 / 가 들어가면 콘솔에서 경로처럼 보일 뿐, 사전 생성 불필요
		String objectKey = prefix + yearMonthSegment(STORAGE_ZONE)
				+ UUID.randomUUID() + extensionFrom(file, contentType);

		try (InputStream in = file.getInputStream()) {
			s3Client.putObject(
					b -> b.bucket(s3Properties.getBucket())
							.key(objectKey)
							.contentType(contentType),
					RequestBody.fromInputStream(in, file.getSize()));
		} catch (Exception e) {
			throw new IllegalStateException("S3 업로드에 실패했습니다: " + e.getMessage(), e);
		}

		String presignedUrl = buildPresignedGetUrl(objectKey);
		return new ImageUploadResponseDTO(
				s3Properties.getBucket(),
				objectKey,
				presignedUrl,
				contentType
		);
	}

	/**
	 * DB에 저장된 값을 API 응답용 조회 URL로 변환합니다.
	 * http(s)는 그대로, objectKey는 /api/images/view 프록시 경로로 변환합니다.
	 */
	public List<String> resolveImageUrls(List<String> storedKeys) {
		if (storedKeys == null || storedKeys.isEmpty()) {
			return List.of();
		}
		return storedKeys.stream()
				.map(this::resolveImageUrl)
				.collect(Collectors.toList());
	}

	public String resolveImageUrl(String stored) {
		if (stored == null || stored.isBlank()) {
			return stored;
		}
		String trimmed = stored.trim();
		if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
			return trimmed;
		}
		if (trimmed.startsWith("/api/images/view")) {
			return trimmed;
		}
		return buildViewUrl(trimmed);
	}

	public String buildViewUrl(String objectKey) {
		validateObjectKey(objectKey);
		return "/api/images/view?objectKey="
				+ URLEncoder.encode(objectKey.trim(), StandardCharsets.UTF_8);
	}

	public void deleteObject(String objectKey) {
		validateObjectKey(objectKey);
		String trimmed = objectKey.trim();
		String prefix = normalizePrefix(s3Properties.getObjectPrefix());
		if (!trimmed.startsWith(prefix)) {
			throw new IllegalArgumentException("삭제할 수 없는 객체 경로입니다.");
		}
		try {
			s3Client.deleteObject(b -> b.bucket(s3Properties.getBucket()).key(trimmed));
		} catch (Exception e) {
			throw new IllegalStateException("S3 삭제에 실패했습니다: " + e.getMessage(), e);
		}
	}

	public void deleteObjectsIfStored(List<String> objectKeys) {
		if (objectKeys == null) {
			return;
		}
		for (String key : objectKeys) {
			if (key == null || key.isBlank()) {
				continue;
			}
			String trimmed = key.trim();
			if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
				continue;
			}
			try {
				deleteObject(trimmed);
			} catch (RuntimeException ignored) {
				// 게시글 삭제 등 연쇄 작업은 S3 실패 시에도 진행
			}
		}
	}

	public StoredObjectDTO openObject(String objectKey) {
		validateObjectKey(objectKey);
		try {
			ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(
					b -> b.bucket(s3Properties.getBucket()).key(objectKey.trim()));
			return new StoredObjectDTO(stream, contentTypeFromKey(objectKey));
		} catch (Exception e) {
			throw new IllegalStateException("이미지 조회에 실패했습니다: " + e.getMessage(), e);
		}
	}

	private static void validateObjectKey(String objectKey) {
		if (objectKey == null || objectKey.isBlank()) {
			throw new IllegalArgumentException("objectKey가 비어 있습니다.");
		}
		String trimmed = objectKey.trim();
		if (trimmed.contains("..") || trimmed.startsWith("/")) {
			throw new IllegalArgumentException("잘못된 objectKey입니다.");
		}
	}

	private static String contentTypeFromKey(String objectKey) {
		String lower = objectKey.toLowerCase(Locale.ROOT);
		if (lower.endsWith(".png")) {
			return "image/png";
		}
		if (lower.endsWith(".gif")) {
			return "image/gif";
		}
		if (lower.endsWith(".webp")) {
			return "image/webp";
		}
		return "image/jpeg";
	}

	private String buildPresignedGetUrl(String objectKey) {
		try {
			return s3Presigner.presignGetObject(p -> p
					.signatureDuration(Duration.ofDays(s3Properties.getPresignedUrlValidityDays()))
					.getObjectRequest(g -> g.bucket(s3Properties.getBucket()).key(objectKey)))
					.url()
					.toString();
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
