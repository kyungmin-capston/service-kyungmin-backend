package com.kyungmin.backend.service_kyungmin_backend.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

	/** 배포 환경에서는 CORS_ALLOWED_ORIGINS 환경변수(콤마 구분)로 프론트엔드 호스트를 넣는다 */
	private List<String> allowedOrigins = List.of("http://localhost:5173");

	/**
	 * Capacitor 앱 WebView origin (Android: https://localhost, iOS: capacitor://localhost).
	 * 환경과 무관한 고정값이므로, 환경변수로 통째로 덮어써지는 allowedOrigins와 분리해 항상 함께 허용한다.
	 */
	private List<String> appOrigins = List.of("https://localhost", "capacitor://localhost");
}
