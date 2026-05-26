package com.kyungmin.backend.service_kyungmin_backend.domain.post.util;

import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class PostImageStorageUtil {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private PostImageStorageUtil() {
	}

	/** objectKey 목록을 DB text 컬럼 값으로 직렬화 (1개면 JSON 없이 단일 문자열) */
	public static String serialize(List<String> objectKeys) {
		if (objectKeys == null || objectKeys.isEmpty()) {
			return null;
		}
		List<String> filtered = objectKeys.stream()
				.filter(key -> key != null && !key.isBlank())
				.map(String::trim)
				.toList();
		if (filtered.isEmpty()) {
			return null;
		}
		if (filtered.size() == 1) {
			return filtered.get(0);
		}
		try {
			return MAPPER.writeValueAsString(filtered);
		} catch (JsonProcessingException e) {
			throw new IllegalArgumentException("이미지 목록 직렬화에 실패했습니다.", e);
		}
	}

	/** DB 값 → objectKey(또는 URL) 목록 (기존 단일 키·JSON 배열 모두 지원) */
	public static List<String> parse(String stored) {
		if (stored == null || stored.isBlank()) {
			return Collections.emptyList();
		}
		String trimmed = stored.trim();
		if (trimmed.startsWith("[")) {
			try {
				List<String> parsed = MAPPER.readValue(trimmed, new TypeReference<List<String>>() {
				});
				if (parsed == null) {
					return Collections.emptyList();
				}
				return parsed.stream()
						.filter(key -> key != null && !key.isBlank())
						.map(String::trim)
						.toList();
			} catch (JsonProcessingException e) {
				throw new IllegalArgumentException("이미지 목록 파싱에 실패했습니다.", e);
			}
		}
		return List.of(trimmed);
	}

	public static String serializeFromSingle(String image) {
		if (image == null || image.isBlank()) {
			return null;
		}
		return image.trim();
	}

	public static List<String> mergeRequestImages(List<String> images, String image) {
		if (images != null && !images.isEmpty()) {
			return images;
		}
		if (image != null && !image.isBlank()) {
			return List.of(image.trim());
		}
		return Collections.emptyList();
	}
}
