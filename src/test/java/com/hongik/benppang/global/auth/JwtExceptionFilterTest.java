package com.hongik.benppang.global.auth;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.hongik.benppang.global.auth.filter.JwtExceptionFilter;
import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.global.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.ObjectMapper;

class JwtExceptionFilterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtExceptionFilter filter = new JwtExceptionFilter(objectMapper);

    @Test
    void 후속_필터에서_CustomException이_던져지면_해당_ErrorCode를_JSON으로_응답에_쓴다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            throw CustomException.from(AUTH_INVALID_TOKEN);
        };

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus())
                .isEqualTo(AUTH_INVALID_TOKEN.getStatus().value());
        assertThat(response.getContentType()).startsWith("application/json");
        ErrorResponse body = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        assertThat(body.errorCodeName()).isEqualTo(AUTH_INVALID_TOKEN.name());
    }

    @Test
    void 후속_필터에서_예상치_못한_RuntimeException이_던져져도_AUTH_INVALID_TOKEN_JSON을_응답에_쓴다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            throw new RuntimeException("unexpected");
        };

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus())
                .isEqualTo(AUTH_INVALID_TOKEN.getStatus().value());
        ErrorResponse body = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);
        assertThat(body.errorCodeName()).isEqualTo(AUTH_INVALID_TOKEN.name());
    }

    @Test
    void 후속_필터가_정상_종료하면_응답에_아무것도_쓰지_않는다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentAsString()).isEmpty();
    }
}
