package com.hongik.benppang.global.auth;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.global.auth.jwt.JwtAuthenticationFilter;
import com.hongik.benppang.global.auth.security.RestAuthenticationEntryPoint;
import com.hongik.benppang.global.exception.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.ObjectMapper;

class RestAuthenticationEntryPointTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestAuthenticationEntryPoint entryPoint = new RestAuthenticationEntryPoint(objectMapper);

    @Test
    void request에_authErrorCode_attribute가_없으면_AUTH_UNAUTHENTICATED_응답을_쓴다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, null);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(response.getContentType()).startsWith("application/json");
        ErrorResponse body = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        assertThat(body.errorCodeName()).isEqualTo(AUTH_UNAUTHENTICATED.name());
        assertThat(body.errorMessage()).isEqualTo(AUTH_UNAUTHENTICATED.getMessage());
    }

    @Test
    void request에_authErrorCode_attribute가_있으면_그_ErrorCode를_응답에_쓴다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(JwtAuthenticationFilter.AUTH_ERROR_CODE_ATTRIBUTE, AUTH_INVALID_TOKEN);
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, null);

        assertThat(response.getStatus())
                .isEqualTo(AUTH_INVALID_TOKEN.getStatus().value());
        ErrorResponse body = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        assertThat(body.errorCodeName()).isEqualTo(AUTH_INVALID_TOKEN.name());
        assertThat(body.errorMessage()).isEqualTo(AUTH_INVALID_TOKEN.getMessage());
    }
}
