package com.minimarket.security.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {

        jwtUtil = new JwtUtil();

        ReflectionTestUtils.setField(
                jwtUtil,
                "secretKey",
                "12345678901234567890123456789012");

        ReflectionTestUtils.setField(
                jwtUtil,
                "jwtExpiration",
                3600000L);

        userDetails = User.withUsername("usuario")
                .password("password123")
                .roles("CLIENTE")
                .build();
    }

    @Test
    @DisplayName("Debe generar un token válido")
    void generarToken_ok() {

        String token = jwtUtil.generarToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Debe extraer el username")
    void extraerUsername_ok() {

        String token = jwtUtil.generarToken(userDetails);

        assertEquals("usuario", jwtUtil.extraerUsername(token));
    }

    @Test
    @DisplayName("Debe validar un token correcto")
    void validarToken_ok() {

        String token = jwtUtil.generarToken(userDetails);

        assertTrue(jwtUtil.validarToken(token, userDetails));
    }

    @Test
    @DisplayName("No debe generar token con usuario nulo")
    void generarToken_usuarioNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtUtil.generarToken(null));
    }


    @Test
    @DisplayName("Token nulo retorna username nulo")
    void extraerUsername_tokenNulo() {

        assertNull(jwtUtil.extraerUsername(null));
    }

    @Test
    @DisplayName("Token vacío retorna username nulo")
    void extraerUsername_tokenVacio() {

        assertNull(jwtUtil.extraerUsername(""));
    }

    @Test
    @DisplayName("Validar token nulo retorna false")
    void validarToken_tokenNulo() {

        assertFalse(jwtUtil.validarToken(null, userDetails));
    }

    @Test
    @DisplayName("Validar usuario nulo retorna false")
    void validarToken_usuarioNulo() {

        String token = jwtUtil.generarToken(userDetails);

        assertFalse(jwtUtil.validarToken(token, null));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la expiración es inválida")
    void generarToken_expiracionInvalida() {

        ReflectionTestUtils.setField(
                jwtUtil,
                "jwtExpiration",
                0L);

        assertThrows(
                IllegalStateException.class,
                () -> jwtUtil.generarToken(userDetails));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la clave es inválida")
    void generarToken_secretKeyInvalida() {

        ReflectionTestUtils.setField(
                jwtUtil,
                "secretKey",
                "123");

        assertThrows(
                IllegalStateException.class,
                () -> jwtUtil.generarToken(userDetails));
    }
}