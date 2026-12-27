package com.onix322.web.cors;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.HttpMethod;

import java.io.IOException;
import java.util.Optional;

@Singleton
public class CorsSecurity implements Filter {

    private final CorsRegistry registry;

    @Inject
    public CorsSecurity(CorsRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;
        String originHeader = httpReq.getHeader("Origin");

        // Simple GET , <img>, blob/multipart downloads, curl and Postman may not send Origin.
        if (originHeader == null) {
            this.handleSimpleCORS(httpReq, httpResp, chain);
            return;
        }

        // But all other CORS requests must go here
        Optional<Origin> registryOrigin = registry.getOrigin(originHeader);

        httpResp.setHeader("Vary", "Origin");

        // if origin is not allowed by user,
        // then return 403
        if (registryOrigin.isEmpty()) {
            httpResp.sendError(HttpServletResponse.SC_FORBIDDEN, "CORS Origin forbidden");
            return;
        }

        this.handleComplexCORS(httpReq, httpResp, chain, registryOrigin.get());
    }

    private void handleSimpleCORS(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        chain.doFilter(request, response);
    }

    private void handleComplexCORS(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Origin origin) throws IOException, ServletException {
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            this.preflight(request, response, origin);
            return;
        }

        if (!origin.isAllowed(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CORS Method forbidden");
            return;
        }

        this.applyOriginHeaders(response, origin);
        response.setHeader("Access-Control-Allow-Origin", origin.getPath());
        if (!origin.getExposedHeaders().isEmpty()) {
            response.setHeader("Access-Control-Expose-Headers", String.join(",", origin.getExposedHeaders()));
        }
        chain.doFilter(request, response);
    }

    private void preflight(HttpServletRequest request, HttpServletResponse response, Origin registryOrigin) throws IOException {
        String requestedMethod = request.getHeader("Access-Control-Request-Method");
        if (requestedMethod != null && !registryOrigin.isAllowed(requestedMethod)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CORS Method forbidden");
            return;
        }

        String requestedHeaders = request.getHeader("Access-Control-Request-Headers");
        if (requestedHeaders != null && !requestedHeaders.isBlank()) {
            boolean allAllowed = java.util.Arrays.stream(requestedHeaders.split(","))
                    .map(String::trim)
                    .filter(h -> !h.isEmpty())
                    .allMatch(registryOrigin::isHeaderAllowed);
            if (!allAllowed) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "CORS Headers forbidden");
                return;
            }
        }

        this.applyOriginHeaders(response, registryOrigin);
        response.setHeader("Access-Control-Allow-Origin", registryOrigin.getPath());
        response.setHeader("Access-Control-Allow-Methods", String.join(",", registryOrigin.getMethods()));
        response.setHeader("Access-Control-Allow-Headers", String.join(",", registryOrigin.getAllowedHeaders()));
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void applyOriginHeaders(HttpServletResponse response, Origin origin) {
        origin.getResponseHeaders().forEach(response::setHeader);
    }
}
