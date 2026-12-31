package com.locketpay.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locketpay.shared.api.ApiResponse;
import com.locketpay.shared.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Enforces Zero-Trust origin protection on /api/v1/admin/** via Cf-Access-Jwt-Assertion when enabled (ADR-05).
 */
@Component
public class CfAccessFilter extends OncePerRequestFilter {

    public static final String CF_ACCESS_HEADER = "Cf-Access-Jwt-Assertion";

    private final boolean cfAccessEnabled;
    private final ObjectMapper objectMapper;

    public CfAccessFilter(
            @Value("${locketpay.security.cf-access-enabled:false}") boolean cfAccessEnabled,
            ObjectMapper objectMapper
    ) {
        this.cfAccessEnabled = cfAccessEnabled;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!cfAccessEnabled || !request.getRequestURI().startsWith("/api/v1/admin")) {
            filterChain.doFilter(request, response);
            return;
        }

        String assertion = request.getHeader(CF_ACCESS_HEADER);
        if (!StringUtils.hasText(assertion) || assertion.split("\\.").length != 3) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(
                    response.getWriter(),
                    ApiResponse.error(ErrorCode.FORBIDDEN_SYSTEM_ADMIN_ONLY.name(), "Missing or invalid Zero-Trust origin assertion")
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
