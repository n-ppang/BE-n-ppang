package com.hongik.benppang.global.auth.filter;

import static com.hongik.benppang.global.exception.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.hongik.benppang.domain.user.domain.Role;
import com.hongik.benppang.domain.user.domain.VerificationStatus;
import com.hongik.benppang.global.auth.dto.PrincipalDetails;
import com.hongik.benppang.global.auth.util.JwtUtil;
import com.hongik.benppang.global.exception.CustomException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtAuthenticationFilterTest {

    private JwtUtil jwtUtil;
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        jwtUtil = mock(JwtUtil.class);
        filter = new JwtAuthenticationFilter(jwtUtil);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    class Authorization_헤더에_유효한_Bearer_토큰이_있을_때 {

        @Test
        void SecurityContext에_PrincipalDetails가_설정된다() throws Exception {
            Long userId = 9L;
            String token = "valid.jwt.token";
            PrincipalDetails parsed = PrincipalDetails.of(userId, Role.ROLE_USER, VerificationStatus.APPROVED);
            when(jwtUtil.parse(token)).thenReturn(parsed);
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer " + token);
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(request, response, chain);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            assertThat(authentication).isNotNull();
            assertThat(authentication.getPrincipal()).isSameAs(parsed);
            verify(chain).doFilter(request, response);
        }
    }

    @Nested
    class Authorization_헤더가_없거나_Bearer_형식이_아닐_때 {

        @Test
        void 헤더가_없으면_SecurityContext를_건드리지_않고_체인을_계속_진행한다() throws Exception {
            MockHttpServletRequest request = new MockHttpServletRequest();
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(request, response, chain);

            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
            verifyNoInteractions(jwtUtil);
            verify(chain).doFilter(request, response);
        }

        @Test
        void Bearer_접두사가_없으면_SecurityContext를_건드리지_않고_체인을_계속_진행한다() throws Exception {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Basic some-credential");
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(request, response, chain);

            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
            verifyNoInteractions(jwtUtil);
            verify(chain).doFilter(request, response);
        }
    }

    @Nested
    class Bearer_토큰이_유효하지_않을_때 {

        @Test
        void JwtService가_던진_CustomException을_그대로_전파한다() {
            String token = "invalid.jwt.token";
            when(jwtUtil.parse(token)).thenThrow(CustomException.from(AUTH_INVALID_TOKEN));
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer " + token);
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = mock(FilterChain.class);

            assertThatThrownBy(() -> filter.doFilter(request, response, chain))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
            verifyNoInteractions(chain);
        }

        @Test
        void Bearer_뒤가_빈_문자열이어도_파싱을_시도하고_예외를_전파한다() {
            when(jwtUtil.parse("")).thenThrow(CustomException.from(AUTH_INVALID_TOKEN));
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader("Authorization", "Bearer ");
            MockHttpServletResponse response = new MockHttpServletResponse();
            FilterChain chain = mock(FilterChain.class);

            assertThatThrownBy(() -> filter.doFilter(request, response, chain))
                    .isInstanceOf(CustomException.class)
                    .extracting("errorCode")
                    .isEqualTo(AUTH_INVALID_TOKEN);
            verifyNoInteractions(chain);
        }
    }
}
