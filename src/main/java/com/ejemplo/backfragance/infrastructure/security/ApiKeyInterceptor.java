package com.ejemplo.backfragance.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    @Value("${api.key}")
    private String validApiKey;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // Ignorar preflight OPTIONS
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String receivedKey = request.getHeader("X-API-Key");

        if (validApiKey.equals(receivedKey)) {
            return true;
        }

        response.setStatus(401);
        response.setContentType("application/json");
        response.getWriter().write("""
            {
                "code": 401,
                "message": "API Key inválida o ausente. Incluye el header X-API-Key"
            }
        """);
        return false;
    }
}