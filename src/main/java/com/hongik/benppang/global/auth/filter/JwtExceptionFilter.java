package com.hongik.benppang.global.auth.filter;

import static com.hongik.benppang.global.exception.ErrorCode.*;

import com.hongik.benppang.global.exception.CustomException;
import com.hongik.benppang.global.exception.ErrorCode;
import com.hongik.benppang.global.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

/**
 * 사용자 인증 중 오류가 발생했을 때 응답하기 위한 필터입니다.
 * Ex: 만료되거나 올바르지 않은 JWT 토큰
 */
@Slf4j
@RequiredArgsConstructor
public class JwtExceptionFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (CustomException e) {
            writeErrorResponse(response, e.getErrorCode());
        } catch (Exception e) {
            log.warn("인증 필터에서 예상치 못한 예외 발생", e);
            writeErrorResponse(response, AUTH_INVALID_TOKEN);
        }
    }

    private void writeErrorResponse(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        log.warn("JWT 인증 실패: {}", errorCode.name());
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), ErrorResponse.from(errorCode));
    }
}
