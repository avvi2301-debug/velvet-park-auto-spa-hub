package com.smartparking.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter to enforce strict HTTP Cache-Control headers on all /api/** endpoints.
 * This guarantees that browser caches (Chrome, Edge, Safari) never serve stale data
 * and every fetch request reads live data directly from the MySQL database.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class NoCacheApiFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;

            String uri = httpRequest.getRequestURI();
            if (uri != null && uri.startsWith("/api/")) {
                httpResponse.setHeader("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate");
                httpResponse.setHeader("Pragma", "no-cache");
                httpResponse.setDateHeader("Expires", 0);
            }
        }
        chain.doFilter(request, response);
    }
}
