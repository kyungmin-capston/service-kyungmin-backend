package com.kyungmin.backend.service_kyungmin_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "s3")
public class S3Properties {

	private String region = "ap-northeast-2";
	/**
	 * S3 호환 저장소 주소 (예: http://10.10.1.210:9000 — DB VM의 SeaweedFS).
	 * 비워두면 AWS S3 기본 엔드포인트를 쓴다.
	 */
	private String endpoint;
	/** SeaweedFS/MinIO 같은 S3 호환 저장소는 버킷을 서브도메인이 아닌 경로(/bucket/key)로 접근해야 한다 */
	private boolean pathStyleAccess = false;
	/** 비워두면 기본 자격증명 체인(~/.aws/credentials, 환경변수 등)을 사용 */
	private String accessKey;
	private String secretKey;
	private String bucket;
	/** 예: images/ — 객체 키 앞에 붙는 경로 */
	private String objectPrefix = "images/";
	/** SigV4 presigned URL 최대 유효기간은 7일 */
	private int presignedUrlValidityDays = 7;
}
