package de.cgm.ecommerce.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

/**
 * Adds a request correlation id to MDC. If client sends X-Request-Id, reuse it.
 */
@Component
public class RequestIdFilter extends OncePerRequestFilter {
    public static final String REQ_ID = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String id = request.getHeader("X-Request-Id");
        if (Objects.isNull(id) || id.isBlank()) id = UUID.randomUUID().toString();
        MDC.put(REQ_ID, id);
        response.setHeader("X-Request-Id", id);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(REQ_ID);
        }
    }
}
