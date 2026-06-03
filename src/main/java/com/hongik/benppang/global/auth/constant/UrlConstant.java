package com.hongik.benppang.global.auth.constant;

import java.util.List;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class UrlConstant {

    public static final String FRONTEND_ORIGIN = "https://fe-n-ppang.vercel.app";
    public static final List<String> ALLOWED_ORIGIN_PATTERNS = List.of(FRONTEND_ORIGIN);

    public static final String SWAGGER_RESOURCES_URL = "/swagger-resources/**";
    public static final String SWAGGER_UI_URL = "/swagger-ui/**";
    public static final String SWAGGER_API_DOCS_URL = "/v3/api-docs/**";
    public static final String[] SWAGGER_URLS = {SWAGGER_RESOURCES_URL, SWAGGER_UI_URL, SWAGGER_API_DOCS_URL};
}
