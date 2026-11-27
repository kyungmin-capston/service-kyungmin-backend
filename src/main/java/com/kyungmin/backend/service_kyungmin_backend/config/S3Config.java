package com.kyungmin.backend.service_kyungmin_backend.config;

import java.net.URI;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@EnableConfigurationProperties(S3Properties.class)
@RequiredArgsConstructor
public class S3Config {

	private final S3Properties s3Properties;

	@Bean
	public S3Client s3Client() {
		S3ClientBuilder builder = S3Client.builder()
				.region(Region.of(s3Properties.getRegion()))
				.credentialsProvider(credentialsProvider())
				.forcePathStyle(s3Properties.isPathStyleAccess());
		if (StringUtils.hasText(s3Properties.getEndpoint())) {
			builder.endpointOverride(URI.create(s3Properties.getEndpoint()));
		}
		return builder.build();
	}

	@Bean
	public S3Presigner s3Presigner() {
		S3Presigner.Builder builder = S3Presigner.builder()
				.region(Region.of(s3Properties.getRegion()))
				.credentialsProvider(credentialsProvider())
				.serviceConfiguration(S3Configuration.builder()
						.pathStyleAccessEnabled(s3Properties.isPathStyleAccess())
						.build());
		if (StringUtils.hasText(s3Properties.getEndpoint())) {
			builder.endpointOverride(URI.create(s3Properties.getEndpoint()));
		}
		return builder.build();
	}

	// presigned URL(최대 7일)은 서명한 자격증명이 살아있는 동안만 유효하므로 배포 환경에서는 고정 액세스 키를 넣는다.
	private AwsCredentialsProvider credentialsProvider() {
		if (StringUtils.hasText(s3Properties.getAccessKey()) && StringUtils.hasText(s3Properties.getSecretKey())) {
			return StaticCredentialsProvider.create(
					AwsBasicCredentials.create(s3Properties.getAccessKey(), s3Properties.getSecretKey()));
		}
		return DefaultCredentialsProvider.builder().build();
	}
}
