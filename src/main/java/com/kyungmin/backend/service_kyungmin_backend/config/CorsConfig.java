package com.kyungmin.backend.service_kyungmin_backend.config;

import java.util.stream.Stream;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

// frontend가 별도 EC2 인스턴스(다른 origin)에서 서빙되므로 브라우저 CORS 허용이 필요하다.
@Configuration
@EnableConfigurationProperties(CorsProperties.class)
@RequiredArgsConstructor
public class CorsConfig implements WebMvcConfigurer {

	private final CorsProperties corsProperties;

	@Override
	public void addCorsMappings(@NonNull CorsRegistry registry) {
		String[] origins = Stream.concat(
				corsProperties.getAllowedOrigins().stream(),
				corsProperties.getAppOrigins().stream())
				.distinct()
				.toArray(String[]::new);

		registry.addMapping("/api/**")
				.allowedOrigins(origins)
				.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
				.allowedHeaders("*")
				.allowCredentials(true);
	}
}
