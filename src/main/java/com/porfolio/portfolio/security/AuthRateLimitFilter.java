package com.porfolio.portfolio.security;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Limite en mémoire (par IP, fenêtre fixe d'une minute) des POST sur /api/auth/login et /api/auth/register.
// Suffisant pour une seule instance ; avec plusieurs instances, utiliser un limiteur partagé (Redis, proxy...).
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000;
    private static final int MAX_TRACKED_KEYS = 10_000;

    private record Window(long start, int count) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int maxPerMinute;

    public AuthRateLimitFilter(int maxPerMinute) {
        this.maxPerMinute = maxPerMinute;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !"POST".equals(request.getMethod())
                || !(path.equals("/api/auth/login") || path.equals("/api/auth/register"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long now = System.currentTimeMillis();
        if (windows.size() > MAX_TRACKED_KEYS) {
            windows.values().removeIf(w -> now - w.start() >= WINDOW_MS);
        }
        String key = request.getRemoteAddr() + request.getRequestURI();
        Window w = windows.merge(key, new Window(now, 1),
                (old, fresh) -> now - old.start() >= WINDOW_MS ? fresh : new Window(old.start(), old.count() + 1));

        if (w.count() > maxPerMinute) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(Math.max(1, (WINDOW_MS - (now - w.start())) / 1000)));
            response.setContentType("application/problem+json");
            response.getWriter().write("{\"status\":429,\"detail\":\"Trop de tentatives, réessayez plus tard\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
