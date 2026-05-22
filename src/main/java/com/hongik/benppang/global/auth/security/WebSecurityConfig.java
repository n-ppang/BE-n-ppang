package com.hongik.benppang.global.auth.security;

import static com.hongik.benppang.global.auth.security.UrlConstant.ALLOWED_ORIGIN_PATTERNS;
import static com.hongik.benppang.global.auth.security.UrlConstant.SWAGGER_URLS;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.security.config.Customizer.withDefaults;

import com.hongik.benppang.global.auth.jwt.JwtAuthenticationFilter;
import com.hongik.benppang.global.property.BasicAuthProperty;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

    private static final String AUTHORITY_APPROVED = "APPROVED";
    private static final String AUTHORITY_ROLE_ADMIN = "ROLE_ADMIN";

    private final BasicAuthProperty basicAuthProperty;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(ALLOWED_ORIGIN_PATTERNS);
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain swaggerFilterChain(HttpSecurity http) throws Exception {
        defaultFilterChain(http);

        http.securityMatcher(SWAGGER_URLS).httpBasic(withDefaults());
        http.authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated());

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        defaultFilterChain(http);

        http.authorizeHttpRequests(authorize -> authorize
                // 비인증 사용자 허용
                .requestMatchers(POST, "/auth/signup", "/auth/login", "/auth/check-student-id", "/auth/check-nickname")
                .permitAll()
                .requestMatchers(GET, "/posts", "/posts/{postId}", "/posts/{postId}/comments")
                .permitAll()
                // 관리자 전용
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")
                // 인증 완료(APPROVED) 또는 관리자만 가능 — 마켓플레이스 행동
                .requestMatchers(
                        POST,
                        "/posts",
                        "/posts/{postId}/close",
                        "/posts/{postId}/comments",
                        "/posts/{postId}/likes",
                        "/posts/{postId}/participations")
                .hasAnyAuthority(AUTHORITY_APPROVED, AUTHORITY_ROLE_ADMIN)
                .requestMatchers(PUT, "/posts/{postId}")
                .hasAnyAuthority(AUTHORITY_APPROVED, AUTHORITY_ROLE_ADMIN)
                .requestMatchers(DELETE, "/posts/{postId}", "/posts/{postId}/likes", "/posts/{postId}/participations")
                .hasAnyAuthority(AUTHORITY_APPROVED, AUTHORITY_ROLE_ADMIN)
                // 그 외 모든 요청은 로그인만 되어 있으면 가능 (인증 상태 무관)
                .anyRequest()
                .authenticated());

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        http.exceptionHandling(eh ->
                eh.authenticationEntryPoint(restAuthenticationEntryPoint).accessDeniedHandler(restAccessDeniedHandler));

        return http.build();
    }

    private void defaultFilterChain(HttpSecurity http) throws Exception {
        http.httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    }

    @Bean
    public InMemoryUserDetailsManager inMemoryUserDetailsManager() {
        UserDetails user = User.withUsername(basicAuthProperty.getUsername())
                .password(passwordEncoder().encode(basicAuthProperty.getPassword()))
                .roles("SWAGGER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
