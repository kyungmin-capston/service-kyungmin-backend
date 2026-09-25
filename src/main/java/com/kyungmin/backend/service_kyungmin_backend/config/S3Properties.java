package com.kyungmin.backend.service_kyungmin_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "s3")
public class S3Properties {

	private String region = "ap-northeast-2";
	/** 비워두면 기본 자격증명 체인(~/.aws/credentials, 환경변수 등)을 사용 */
	private String accessKey;
	private String secretKey;
	private String bucket;
	/** 예: images/ — 객체 키 앞에 붙는 경로 */
	private String objectPrefix = "images/";
	/** SigV4 presigned URL 최대 유효기간은 7일 */
	private int presignedUrlValidityDays = 7;
}
