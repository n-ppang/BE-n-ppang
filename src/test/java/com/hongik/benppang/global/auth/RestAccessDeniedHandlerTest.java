package com.hongik.benppang.global.auth;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.global.auth.security.RestAccessDeniedHandler;
import com.hongik.benppang.global.exception.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.ObjectMapper;

class RestAccessDeniedHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestAccessDeniedHandler handler = new RestAccessDeniedHandler(objectMapper);

    @Test
    void AUTH_FORBIDDEN_ErrorResponse_JSON을_응답에_쓴다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, null);

        assertThat(response.getStatus()).isEqualTo(AUTH_FORBIDDEN.getStatus().value());
        assertThat(response.getContentType()).startsWith("application/json");
        ErrorResponse body = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        assertThat(body.errorCodeName()).isEqualTo(AUTH_FORBIDDEN.name());
        assertThat(body.errorMessage()).isEqualTo(AUTH_FORBIDDEN.getMessage());
    }
}
