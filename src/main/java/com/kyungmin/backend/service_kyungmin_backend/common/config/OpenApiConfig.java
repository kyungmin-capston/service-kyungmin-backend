package com.kyungmin.backend.service_kyungmin_backend.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("경민대 캡스톤 개발서버 API")
                        .version("v1")
                        .description("경민대 캡스톤 백엔드 API 문서"));
    }
}
