package com.minimarket.security.filter;

import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtUtil jwtUtil;
    private CustomUserDetailsService userDetailsService;
    private ActividadSeguridadService actividadSeguridadService;
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {

        jwtUtil = mock(JwtUtil.class);
        userDetailsService = mock(CustomUserDetailsService.class);
        actividadSeguridadService = mock(ActividadSeguridadService.class);
        filterChain = mock(FilterChain.class);

        filter = new JwtAuthenticationFilter(
                jwtUtil,
                userDetailsService,
                actividadSeguridadService);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clean() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("No debe autenticar si no existe Authorization")
    void noAuthorizationHeader() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("Debe ignorar Authorization sin Bearer")
    void authorizationWithoutBearer() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "TOKEN");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        verify(actividadSeguridadService)
                .registrar(
                        isNull(),
                        eq("TOKEN_FORMATO_INVALIDO"),
                        anyString(),
                        anyString());

        verify(filterChain).doFilter(request, response);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("Debe ignorar Bearer vacío")
    void emptyBearer() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer ");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        verify(actividadSeguridadService)
                .registrar(
                        isNull(),
                        eq("TOKEN_VACIO"),
                        anyString(),
                        anyString());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Debe autenticar correctamente")
    void validToken() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        UserDetails user = User.withUsername("usuario")
                .password("123456")
                .roles("CLIENTE")
                .build();

        when(jwtUtil.extraerUsername("token"))
                .thenReturn("usuario");

        when(userDetailsService.loadUserByUsername("usuario"))
                .thenReturn(user);

        when(jwtUtil.validarToken("token", user))
                .thenReturn(true);

        filter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Debe limpiar contexto cuando ocurre excepción")
    void exceptionCleaningContext() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtUtil.extraerUsername("token"))
                .thenThrow(new RuntimeException());

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain).doFilter(request, response);
    }
}