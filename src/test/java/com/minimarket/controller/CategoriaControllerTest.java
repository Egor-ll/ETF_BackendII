package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.assembler.CategoriaModelAssembler;
import com.minimarket.entity.Categoria;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import com.minimarket.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CategoriaController.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoriaService categoriaService;

    @MockBean
    private CategoriaModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private ActividadSeguridadService actividadSeguridadService;

    @BeforeEach
    void setUp() {
        when(assembler.toModel(any(Categoria.class)))
                .thenAnswer(invocation ->
                        EntityModel.of(invocation.getArgument(0)));
    }

    private Categoria crearCategoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");
        return categoria;
    }

    @Test
    @DisplayName("GET /api/categorias - listar categorías")
    @WithMockUser(roles = "CLIENTE")
    void listarCategorias_returnsOk() throws Exception {

        when(categoriaService.findAll())
                .thenReturn(List.of(crearCategoria()));

        mockMvc.perform(get("/api/categorias")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/categorias/{id} - éxito")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCategoriaPorId_returnsOk() throws Exception {

        when(categoriaService.findById(1L))
                .thenReturn(crearCategoria());

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/categorias/{id} - id inválido")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCategoriaPorId_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/categorias/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("debe ser válido")));
    }

    @Test
    @DisplayName("GET /api/categorias/{id} - no encontrada")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCategoriaPorId_notFound_returns404() throws Exception {

        when(categoriaService.findById(10L))
                .thenReturn(null);

        mockMvc.perform(get("/api/categorias/10"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/categorias")
    @WithMockUser(roles = "EMPLEADO")
    void guardarCategoria_returnsCreated() throws Exception {

        Categoria categoria = new Categoria();
        categoria.setNombre("Aseo");

        when(categoriaService.save(any(Categoria.class)))
                .thenAnswer(inv -> {
                    Categoria c = inv.getArgument(0);
                    c.setId(5L);
                    return c;
                });

        mockMvc.perform(post("/api/categorias")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("PUT /api/categorias/{id} - éxito")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarCategoria_returnsOk() throws Exception {

        when(categoriaService.findById(1L))
                .thenReturn(crearCategoria());

        when(categoriaService.save(any(Categoria.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Categoria categoria = new Categoria();
        categoria.setNombre("Congelados");

        mockMvc.perform(put("/api/categorias/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/categorias/{id} - id inválido")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarCategoria_invalidId_returns400() throws Exception {

        Categoria categoria = new Categoria();
        categoria.setNombre("Congelados");

        mockMvc.perform(put("/api/categorias/0")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/categorias/{id} - no encontrada")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarCategoria_notFound_returns404() throws Exception {

        when(categoriaService.findById(15L))
                .thenReturn(null);

        Categoria categoria = new Categoria();
        categoria.setNombre("Congelados");

        mockMvc.perform(put("/api/categorias/15")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/categorias/{id} - éxito")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarCategoria_returnsNoContent() throws Exception {

        when(categoriaService.findById(1L))
                .thenReturn(crearCategoria());

        doNothing().when(categoriaService).deleteById(1L);

        mockMvc.perform(delete("/api/categorias/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(categoriaService).deleteById(1L);
    }

    @Test
    @DisplayName("DELETE /api/categorias/{id} - id inválido")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarCategoria_invalidId_returns400() throws Exception {

        mockMvc.perform(delete("/api/categorias/0")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/categorias/{id} - no encontrada")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarCategoria_notFound_returns404() throws Exception {

        when(categoriaService.findById(99L))
                .thenReturn(null);

        mockMvc.perform(delete("/api/categorias/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}