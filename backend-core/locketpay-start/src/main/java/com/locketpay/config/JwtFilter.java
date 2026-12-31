package com.locketpay.config;

import com.locketpay.identity.application.port.out.JwtProviderPort;
import com.locketpay.identity.application.port.out.TokenVersionCachePort;
import com.locketpay.identity.application.port.out.UserRepositoryPort;
import com.locketpay.identity.domain.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Validates JWT Access Token against Redis fast-reject cache and PostgreSQL SSOT (ADR-05).
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProviderPort jwtProvider;
    private final TokenVersionCachePort tokenVersionCache;
    private final UserRepositoryPort userRepository;

    public JwtFilter(
            JwtProviderPort jwtProvider,
            TokenVersionCachePort tokenVersionCache,
            UserRepositoryPort userRepository
    ) {
        this.jwtProvider = jwtProvider;
        this.tokenVersionCache = tokenVersionCache;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String rawToken = header.substring(BEARER_PREFIX.length()).trim();
        Optional<JwtProviderPort.JwtClaims> claimsOpt = jwtProvider.parseAndValidate(rawToken);
        if (claimsOpt.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        JwtProviderPort.JwtClaims claims = claimsOpt.get();

        // Fast-reject if Redis cache already holds a newer token_version
        Optional<Integer> cachedTv = tokenVersionCache.getTokenVersion(claims.userId());
        if (cachedTv.isPresent() && claims.tokenVersion() < cachedTv.get()) {
            filterChain.doFilter(request, response);
            return;
        }

        // MVP SSOT verification at PostgreSQL (fail-closed)
        Optional<User> userOpt = userRepository.findById(claims.userId());
        if (userOpt.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        User user = userOpt.get();
        if (!user.isActive() || user.getTokenVersion() != claims.tokenVersion()) {
            filterChain.doFilter(request, response);
            return;
        }

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user.getId(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getSystemRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
    }
}
