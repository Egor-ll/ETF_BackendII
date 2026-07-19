package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.assembler.ProductoModelAssembler;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import com.minimarket.service.ProductoService;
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

@WebMvcTest(controllers = ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private ProductoModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private ActividadSeguridadService actividadSeguridadService;

    @BeforeEach
    void setUp() {

        when(assembler.toModel(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto producto = invocation.getArgument(0);
                    return EntityModel.of(producto);
                });
    }

    private Categoria createMockCategoria() {

        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Alimentos");
        return cat;
    }

    @Test
    @DisplayName("GET /api/productos - listar con rol CLIENTE")
    @WithMockUser(roles = "CLIENTE")
    void listarProductos_withClienteRole_returnsOk() throws Exception {

        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Arroz");

        when(productoService.findAll())
                .thenReturn(List.of(p1));

        mockMvc.perform(get("/api/productos")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/productos - crear con rol EMPLEADO + CSRF")
    @WithMockUser(roles = "EMPLEADO")
    void guardarProducto_withEmpleado_sanitizesAndReturnsCreated() throws Exception {

        Producto input = new Producto();
        input.setNombre("Arroz Blanco");
        input.setPrecio(100.0);
        input.setStock(10);
        input.setCategoria(createMockCategoria());

        when(productoService.save(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto producto = invocation.getArgument(0);
                    producto.setId(99L);
                    return producto;
                });

        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("PUT /api/productos/{id} - éxito con rol EMPLEADO")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarProducto_success_returnsOk() throws Exception {

        Categoria categoria = createMockCategoria();

        Producto existente = new Producto();
        existente.setId(7L);
        existente.setNombre("Original");
        existente.setPrecio(50.0);
        existente.setStock(5);
        existente.setCategoria(categoria);

        when(productoService.findById(7L))
                .thenReturn(existente);

        when(productoService.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Producto editado = new Producto();
        editado.setNombre("Editado");
        editado.setPrecio(60.0);
        editado.setStock(7);
        editado.setCategoria(categoria);

        mockMvc.perform(put("/api/productos/7")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(editado))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - requiere ADMINISTRADOR")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarProducto_withAdmin_returnsNoContent() throws Exception {

        Producto producto = new Producto();
        producto.setId(20L);

        when(productoService.findById(20L))
                .thenReturn(producto);

        doNothing().when(productoService).deleteById(20L);

        mockMvc.perform(delete("/api/productos/20")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(productoService).deleteById(20L);
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - 404 si no existe")
    @WithMockUser(roles = "EMPLEADO")
    void eliminarProducto_notFound_returns404() throws Exception {

        when(productoService.findById(30L))
                .thenReturn(null);

        mockMvc.perform(delete("/api/productos/30")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/productos/{id} - id inválido -> 400")
    @WithMockUser(roles = "CLIENTE")
    void obtenerProducto_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/productos/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("debe ser válido")));
    }
}