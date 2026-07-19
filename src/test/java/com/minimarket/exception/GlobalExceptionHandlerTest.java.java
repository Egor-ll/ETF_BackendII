package com.minimarket.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentNotValidException")
    void manejarValidaciones() throws NoSuchMethodException {

        BeanPropertyBindingResult binding =
                new BeanPropertyBindingResult(new Object(), "obj");

        binding.addError(new FieldError(
                "obj",
                "nombre",
                "Campo obligatorio"));

        Method method = Dummy.class.getMethod("dummy", String.class);

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(
                        new MethodParameter(method, 0),
                        binding);

        var response = handler.manejarValidaciones(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, Object> body = response.getBody();

        assertNotNull(body);
        assertEquals(false, body.get("success"));
        assertEquals(400, body.get("status"));
    }

    @Test
    @DisplayName("Debe manejar ConstraintViolationException")
    void manejarRestricciones() {

        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);

        when(path.toString()).thenReturn("username");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("inválido");

        ConstraintViolationException ex =
                new ConstraintViolationException(Set.of(violation));

        var response = handler.manejarRestricciones(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar MethodArgumentTypeMismatchException")
    void manejarTipoParametroInvalido() {

        MethodArgumentTypeMismatchException ex =
                new MethodArgumentTypeMismatchException(
                        "abc",
                        Long.class,
                        "id",
                        null,
                        new IllegalArgumentException());

        var response = handler.manejarTipoParametroInvalido(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar JSON inválido")
    void manejarJsonInvalido() {

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("JSON inválido");

        var response = handler.manejarJsonInvalido(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar DataIntegrityViolationException")
    void manejarIntegridad() {

        DataIntegrityViolationException ex =
                new DataIntegrityViolationException("error");

        var response = handler.manejarErrorIntegridad(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar AccessDeniedException")
    void manejarAccesoDenegado() {

        AccessDeniedException ex =
                new AccessDeniedException("denegado");

        var response = handler.manejarAccesoDenegado(ex);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar AuthenticationException")
    void manejarNoAutenticado() {

        BadCredentialsException ex =
                new BadCredentialsException("credenciales");

        var response = handler.manejarNoAutenticado(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar IllegalArgumentException")
    void manejarArgumentoInvalido() {

        IllegalArgumentException ex =
                new IllegalArgumentException("dato inválido");

        var response = handler.manejarArgumentoInvalido(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Debe manejar Exception general")
    void manejarErrorGeneral() {

        Exception ex = new Exception("error");

        var response = handler.manejarErrorGeneral(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    static class Dummy {

        public void dummy(String valor) {
        }
    }
}