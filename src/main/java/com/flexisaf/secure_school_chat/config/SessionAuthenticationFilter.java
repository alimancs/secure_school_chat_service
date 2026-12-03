package com.flexisaf.secure_school_chat.config;

import com.flexisaf.secure_school_chat.repository.SessionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class SessionAuthenticationFilter extends OncePerRequestFilter {
    private final SessionRepository sessionRepository;

    public SessionAuthenticationFilter(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7).trim();
            if (!token.isEmpty()) {
                sessionRepository.findBySessionToken(token)
                        .filter(session -> Boolean.TRUE.equals(session.getIsActive()))
                        .filter(session -> session.getExpiresAt().isAfter(Instant.now()))
                        .ifPresent(session -> {
                            UUID accountId = session.getUser().getId();
                            var authentication = new UsernamePasswordAuthenticationToken(
                                    accountId,
                                    null,
                                    java.util.List.of());
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        });
            }
        }
        filterChain.doFilter(request, response);
    }
}
