package com.hongik.benppang.global.auth.config;

import static com.hongik.benppang.global.auth.constant.UrlConstant.ALLOWED_ORIGIN_PATTERNS;
import static com.hongik.benppang.global.auth.constant.UrlConstant.SWAGGER_URLS;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.security.config.Customizer.withDefaults;

import com.hongik.benppang.global.auth.filter.JwtAuthenticationFilter;
import com.hongik.benppang.global.auth.filter.JwtExceptionFilter;
import com.hongik.benppang.global.auth.util.JwtUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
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
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableConfigurationProperties({BasicAuthProperty.class, JwtProperty.class})
public class WebSecurityConfig {

    private static final String AUTHORITY_APPROVED = "APPROVED";
    private static final String AUTHORITY_ROLE_ADMIN = "ROLE_ADMIN";

    private final BasicAuthProperty basicAuthProperty;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;
    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;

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
                // 미 로그인 사용자도 허용
                .requestMatchers(POST, "/auth/signup", "/auth/login", "/auth/check-student-id", "/auth/check-nickname")
                .permitAll()
                .requestMatchers(GET, "/posts", "/posts/{postId}", "/posts/{postId}/comments")
                .permitAll()
                .requestMatchers(GET, "/shares", "/shares/{shareId}")
                .permitAll()
                // 관리자 전용
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")
                // 게스트(인증 미완료) 도 허용: 본인 정보 조회/수정, 기숙사 인증 요청
                .requestMatchers("/users/me", "/users/me/**")
                .authenticated()
                .requestMatchers(POST, "/verifications")
                .authenticated()
                .requestMatchers(POST, "/images")
                .authenticated()
                // 그 외 모든 요청: 인증 완료(APPROVED) 또는 관리자만 가능
                .anyRequest()
                .hasAnyAuthority(AUTHORITY_APPROVED, AUTHORITY_ROLE_ADMIN));

        http.addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(new JwtExceptionFilter(objectMapper), JwtAuthenticationFilter.class);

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
