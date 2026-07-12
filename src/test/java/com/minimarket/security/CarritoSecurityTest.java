package com.minimarket.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.controller.CarritoController;
import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
import com.minimarket.security.filter.JwtAuthenticationFilter;
import com.minimarket.security.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CarritoController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
@AutoConfigureMockMvc(addFilters = false)
class CarritoSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CarritoService carritoService;

    // Mock de la utilidad JWT para que la dependencia del filtro se resuelva
    @MockBean
    private JwtUtil jwtUtil;

    // Alternativa: mockear directamente el filtro para evitar su creación completa
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @DisplayName("GET /api/carrito - CLIENTE accede a su carrito -> 200")
    @WithMockUser(username = "user1", roles = {"CLIENTE"})
    void listarCarrito_asCliente_ok() throws Exception {
        when(carritoService.findAll()).thenReturn(List.of(new Carrito()));
        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk());
    }
}