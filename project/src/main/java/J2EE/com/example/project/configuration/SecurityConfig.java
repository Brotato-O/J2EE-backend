package J2EE.com.example.project.configuration;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.DispatcherType;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import J2EE.com.example.project.dto.response.ApiResponse;
import J2EE.com.example.project.exception.ErrorCode;
import J2EE.com.example.project.service.impl.CustomUserDetailsService;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final CustomUserDetailsService userDetailsService;
        private final ObjectMapper objectMapper;
        private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
        private final OAuth2LoginFailureHandler oAuth2LoginFailureHandler;

        @Value("${app.frontend-url:http://localhost:5173}")
        private String frontendUrl;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
                provider.setPasswordEncoder(passwordEncoder());
                return provider;
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        AuthenticationConfiguration configuration) throws Exception {
                return configuration.getAuthenticationManager();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();

                // Frontend React (local & Vercel)
                configuration.setAllowedOriginPatterns(
                                List.of(
                                                "http://localhost:5173",
                                                "http://127.0.0.1:5173",
                                                "https://*.vercel.app",
                                                frontendUrl));

                configuration.setAllowedMethods(
                                List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

                configuration.setAllowedHeaders(List.of("*"));

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }

        // =========================
        // OAUTH2 GOOGLE LOGIN HANDSHAKE CHAIN
        // =========================
        @Bean
        @Order(1)
        public SecurityFilterChain oauth2SecurityFilterChain(HttpSecurity http) throws Exception {
                http
                                .securityMatcher("/oauth2/**", "/login/oauth2/**")
                                .cors(cors -> {
                                })
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.IF_REQUIRED))
                                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                                .oauth2Login(oauth2 -> oauth2
                                                .successHandler(oAuth2LoginSuccessHandler)
                                                .failureHandler(oAuth2LoginFailureHandler));

                return http.build();
        }

        // =========================
        // REST API + JWT SECURITY CHAIN
        // =========================
        @Bean
        @Order(2)
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                                .cors(cors -> {
                                })
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))
                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint((request, response, authException) -> {
                                                        writeSecurityError(response, 401,
                                                                        ErrorCode.AUTHENTICATION_REQUIRED.getMessage());
                                                })
                                                .accessDeniedHandler((request, response, accessDeniedException) ->
                                                        writeSecurityError(response, 403,
                                                                        ErrorCode.ACCESS_DENIED.getMessage())))
                                .authenticationProvider(authenticationProvider())
                                .authorizeHttpRequests(auth -> auth
                                                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD)
                                                .permitAll()
                                                .requestMatchers("/error")
                                                .permitAll()
                                                .requestMatchers(
                                                                "/api/v1/auth/register",
                                                                "/api/v1/auth/login",
                                                                "/api/v1/auth/google",
                                                                "/api/v1/auth/forgot-password",
                                                                "/api/v1/auth/reset-password")
                                                .permitAll()
                                                .requestMatchers(
                                                                "/api/v1/fulfillments/webhooks/ghn",
                                                                "/api/v1/payments/webhooks/vietqr",
                                                                "/api/v1/payments/webhooks/vnpay",
                                                                "/api/v1/payments/vnpay/return")
                                                .permitAll()
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/v1/products",
                                                                "/api/v1/products/**")
                                                .permitAll()
                                                .requestMatchers("/api/cart/**").permitAll()
                                                .requestMatchers("/images/**", "/uploads/**", "/static/**", "/*.png",
                                                                "/*.jpg", "/*.svg")
                                                .permitAll()
                                                .anyRequest().authenticated())
                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        private void writeSecurityError(jakarta.servlet.http.HttpServletResponse response,
                        int status, String message) throws IOException {
                response.setStatus(status);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(objectMapper.writeValueAsString(
                                ApiResponse.<Void>builder()
                                                .code(status)
                                                .message(message)
                                                .data(null)
                                                .build()));
        }
}
