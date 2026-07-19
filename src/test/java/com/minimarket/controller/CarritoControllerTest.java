package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.assembler.CarritoModelAssembler;
import com.minimarket.dto.CarritoRequest;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import com.minimarket.service.CarritoService;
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

@WebMvcTest(controllers = CarritoController.class)
class CarritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CarritoService carritoService;

    @MockBean
    private CarritoModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private ActividadSeguridadService actividadSeguridadService;

    @BeforeEach
    void setUp() {

        when(assembler.toModel(any(Carrito.class)))
                .thenAnswer(invocation -> {

                    Carrito carrito = invocation.getArgument(0);
                    return EntityModel.of(carrito);

                });
    }

    private Categoria createCategoria() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lácteos");

        return categoria;
    }

    private Producto createProducto() {

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(10);
        producto.setCategoria(createCategoria());

        return producto;
    }

    private Usuario createUsuario() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        return usuario;
    }

    private Carrito createCarrito() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(createUsuario());
        carrito.setProducto(createProducto());
        carrito.setCantidad(2);

        return carrito;
    }

    private CarritoRequest createRequest() {

        CarritoRequest request = new CarritoRequest();
        request.setUsuarioId(1L);
        request.setProductoId(1L);
        request.setCantidad(2);

        return request;
    }

    @Test
    @DisplayName("GET /api/carrito - listar carritos")
    @WithMockUser(roles = "CLIENTE")
    void listarCarrito_returnsOk() throws Exception {

        when(carritoService.findAll())
                .thenReturn(List.of(createCarrito()));

        mockMvc.perform(get("/api/carrito")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/carrito/{id} - éxito")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCarritoPorId_returnsOk() throws Exception {

        when(carritoService.findById(1L))
                .thenReturn(createCarrito());

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/carrito/{id} - id inválido")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCarritoPorId_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/carrito/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("debe ser válido")));
    }

    @Test
    @DisplayName("GET /api/carrito/{id} - no encontrado")
    @WithMockUser(roles = "CLIENTE")
    void obtenerCarritoPorId_notFound_returns404() throws Exception {

        when(carritoService.findById(10L))
                .thenReturn(null);

        mockMvc.perform(get("/api/carrito/10"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/carrito - éxito")
    @WithMockUser(roles = "CLIENTE")
    void agregarProducto_success_returnsCreated() throws Exception {

        when(carritoService.agregarProducto(1L, 1L, 2))
                .thenReturn(createCarrito());

        mockMvc.perform(post("/api/carrito")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest())))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/carrito - IllegalArgumentException")
    @WithMockUser(roles = "CLIENTE")
    void agregarProducto_illegalArgument_returns400() throws Exception {

        when(carritoService.agregarProducto(1L, 1L, 2))
                .thenThrow(new IllegalArgumentException("Stock insuficiente"));

        mockMvc.perform(post("/api/carrito")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Stock insuficiente")));
    }

    @Test
    @DisplayName("POST /api/carrito - excepción interna")
    @WithMockUser(roles = "CLIENTE")
    void agregarProducto_exception_returns500() throws Exception {

        when(carritoService.agregarProducto(1L, 1L, 2))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/api/carrito")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest())))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(containsString("Error interno")));
    }

    @Test
    @DisplayName("PUT /api/carrito/{id} - éxito")
    @WithMockUser(roles = "CLIENTE")
    void actualizarCarrito_returnsOk() throws Exception {

        when(carritoService.findById(1L))
                .thenReturn(createCarrito());

        when(carritoService.save(any(Carrito.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Carrito carrito = createCarrito();
        carrito.setCantidad(5);

        mockMvc.perform(put("/api/carrito/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(carrito)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/carrito/{id} - id inválido")
    @WithMockUser(roles = "CLIENTE")
    void actualizarCarrito_invalidId_returns400() throws Exception {

        mockMvc.perform(put("/api/carrito/0")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createCarrito())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/carrito/{id} - no encontrado")
    @WithMockUser(roles = "CLIENTE")
    void actualizarCarrito_notFound_returns404() throws Exception {

        when(carritoService.findById(99L))
                .thenReturn(null);

        mockMvc.perform(put("/api/carrito/99")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createCarrito())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/carrito/{id} - éxito")
    @WithMockUser(roles = "EMPLEADO")
    void eliminarCarrito_returnsNoContent() throws Exception {

        when(carritoService.findById(1L))
                .thenReturn(createCarrito());

        doNothing().when(carritoService).deleteById(1L);

        mockMvc.perform(delete("/api/carrito/1")
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(carritoService).deleteById(1L);
    }

    @Test
    @DisplayName("DELETE /api/carrito/{id} - id inválido")
    @WithMockUser(roles = "EMPLEADO")
    void eliminarCarrito_invalidId_returns400() throws Exception {

        mockMvc.perform(delete("/api/carrito/0")
                .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/carrito/{id} - no encontrado")
    @WithMockUser(roles = "EMPLEADO")
    void eliminarCarrito_notFound_returns404() throws Exception {

        when(carritoService.findById(99L))
                .thenReturn(null);

        mockMvc.perform(delete("/api/carrito/99")
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

}