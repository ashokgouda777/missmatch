package com.missmatch.notification.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class ApiKeyConfig implements WebMvcConfigurer {

    @Value("${app.api.key:}")
    private String apiKey;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    Object handler
            ) throws Exception {
                if (apiKey == null || apiKey.isBlank()) {
                    return true;
                }
                if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                    return true;
                }
                String provided = request.getHeader("X-API-Key");
                if (apiKey.equals(provided)) {
                    return true;
                }
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"error\":\"Invalid or missing X-API-Key\"}");
                return false;
            }
        }).excludePathPatterns(
                "/health",
                "/api/notifications/health",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/error"
        );
    }
}
