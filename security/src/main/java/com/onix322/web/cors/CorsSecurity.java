package com.onix322.web.cors;


import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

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
        String originRaw = httpReq.getHeader("Origin");

        // GET navigation, blob/multipart downloads, curl and Postman may not send Origin.
        if (originRaw == null) {
            chain.doFilter(request, response);
            return;
        }

        Origin origin = registry.getOrigin(originRaw);

        httpResp.addHeader("Vary", "Origin");

        if (origin == null) {
            throw new ServletException("CORS Origin: " + originRaw + " not allowed");
        }

        boolean allowed = registry.isAllowed(origin, httpReq.getMethod());

        if (!allowed) {
            throw new ServletException("CORS Origin: " + origin.getPath() + " with method: " + httpReq.getMethod() + " not allowed");
        }

        httpResp.setHeader("Access-Control-Allow-Origin", origin.getPath());

        if ("OPTIONS".equalsIgnoreCase(httpReq.getMethod())) {
            httpResp.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
            httpResp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        chain.doFilter(request, response);
    }
}
