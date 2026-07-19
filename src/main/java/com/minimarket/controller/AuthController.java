package com.minimarket.controller;

import com.minimarket.security.model.LoginRequest;
import com.minimarket.security.model.LoginResponse;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Operaciones relacionadas con la autenticación de usuarios.")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    private final ActividadSeguridadService actividadSeguridadService;

    public AuthController(AuthenticationConfiguration authenticationConfiguration,
            JwtUtil jwtUtil,
            CustomUserDetailsService customUserDetailsService,
            ActividadSeguridadService actividadSeguridadService) throws Exception {
        this.authenticationManager = authenticationConfiguration.getAuthenticationManager();
        this.jwtUtil = jwtUtil;
        this.customUserDetailsService = customUserDetailsService;
        this.actividadSeguridadService = actividadSeguridadService;
    }

    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario y devuelve un token JWT válido.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {

        sanitizarLoginRequest(loginRequest);

        String username = loginRequest.getUsername();
        String ipOrigen = request.getRemoteAddr();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            loginRequest.getPassword()));

            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

            String token = jwtUtil.generarToken(userDetails);

            actividadSeguridadService.registrar(
                    username,
                    "LOGIN_EXITOSO",
                    "Inicio de sesión correcto",
                    ipOrigen);

            return ResponseEntity.ok(new LoginResponse(token));

        } catch (Exception e) {
            actividadSeguridadService.registrar(
                    username,
                    "LOGIN_FALLIDO",
                    "Intento de inicio de sesión con credenciales inválidas",
                    ipOrigen);

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Usuario o contraseña incorrectos");
        }
    }

    private void sanitizarLoginRequest(LoginRequest loginRequest) {
        if (loginRequest.getUsername() != null) {
            loginRequest.setUsername(loginRequest.getUsername().trim());
        }
    }
}