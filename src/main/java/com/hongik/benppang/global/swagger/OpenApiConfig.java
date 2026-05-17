package com.hongik.benppang.global.swagger;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "엔빵 API", version = "v0.0.1", description = "기숙사생 공동 구매 플랫폼 '엔빵' API 명세 (껍데기 구현 단계)"))
public class OpenApiConfig {}
