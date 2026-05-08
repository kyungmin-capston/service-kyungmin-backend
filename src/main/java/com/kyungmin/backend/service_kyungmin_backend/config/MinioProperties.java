package com.kyungmin.backend.service_kyungmin_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

	private String endpoint = "http://127.0.0.1:9000";
	private String accessKey;
	private String secretKey;
	private String bucket = "capston-image";
	/** 예: images/ — 객체 키 앞에 붙는 경로 */
	private String objectPrefix = "images/";
	private int presignedUrlValidityDays = 7;
}
