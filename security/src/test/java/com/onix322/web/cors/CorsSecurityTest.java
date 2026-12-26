package com.onix322.web.cors;

import com.onix322.http.HttpMethod;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CorsSecurityTest {

    @Mock
    private FilterChain filterChain;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private CorsSecurity corsSecurity;
    private Path path;

    @BeforeEach
    void setUp() {
        path = Path.of("test");
        Origin origin = new Origin(path.toString()).allowMethod(HttpMethod.DELETE);
        CorsRegistry registry = new CorsRegistry();
        registry.allowOrigin(origin);
        corsSecurity = new CorsSecurity(registry);
    }

    @Test
    void corsTestWhenOriginIsNull() throws Exception {
        //when
        when(request.getHeader("Origin")).thenReturn(null);
        corsSecurity.doFilter(request, response, filterChain);
        //then
        verify(filterChain).doFilter(request, response);
    }


    @Test
    void corsTestWhenOriginIsNotAllowed() throws Exception {
        //when
        when(request.getHeader("Origin")).thenReturn(path.toString());
        when(request.getMethod()).thenReturn("POST");
        //then
        Assertions.assertThrows(ServletException.class, () -> corsSecurity.doFilter(request, response, filterChain));
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void corsTestWhenOriginIsAllowed() throws Exception {
        //when
        when(request.getHeader("Origin")).thenReturn(path.toString());
        when(request.getMethod()).thenReturn("DELETE");
        //then
        corsSecurity.doFilter(request, response, filterChain);
        verify(filterChain).doFilter(request, response);
    }
}
