package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.assembler.DetalleVentaModelAssembler;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.ActividadSeguridadService;
import com.minimarket.service.DetalleVentaService;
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

import java.util.Date;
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

@WebMvcTest(controllers = DetalleVentaController.class)
class DetalleVentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DetalleVentaService detalleVentaService;

    @MockBean
    private DetalleVentaModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private ActividadSeguridadService actividadSeguridadService;

    @BeforeEach
    void setUp() {

        when(assembler.toModel(any(DetalleVenta.class)))
                .thenAnswer(invocation -> {

                    DetalleVenta detalle = invocation.getArgument(0);
                    return EntityModel.of(detalle);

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
        producto.setStock(20);
        producto.setCategoria(createCategoria());

        return producto;
    }

    private Usuario createUsuario() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        return usuario;
    }

    private Venta createVenta() {

        Venta venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(createUsuario());
        venta.setFecha(new Date());

        return venta;
    }

    private DetalleVenta createDetalle() {

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setVenta(createVenta());
        detalle.setProducto(createProducto());
        detalle.setCantidad(2);
        detalle.setPrecio(1200.0);

        return detalle;
    }    @Test
    @DisplayName("GET /api/detalle-ventas - listar")
    @WithMockUser(roles = "EMPLEADO")
    void listarDetalleVentas_returnsOk() throws Exception {

        when(detalleVentaService.findAll())
                .thenReturn(List.of(createDetalle()));

        mockMvc.perform(get("/api/detalle-ventas")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/detalle-ventas/{id} - éxito")
    @WithMockUser(roles = "CLIENTE")
    void obtenerDetalleVentaPorId_returnsOk() throws Exception {

        when(detalleVentaService.findById(1L))
                .thenReturn(createDetalle());

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/detalle-ventas/{id} - id inválido")
    @WithMockUser(roles = "CLIENTE")
    void obtenerDetalleVentaPorId_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/detalle-ventas/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("debe ser válido")));
    }

    @Test
    @DisplayName("GET /api/detalle-ventas/{id} - no encontrado")
    @WithMockUser(roles = "CLIENTE")
    void obtenerDetalleVentaPorId_notFound_returns404() throws Exception {

        when(detalleVentaService.findById(50L))
                .thenReturn(null);

        mockMvc.perform(get("/api/detalle-ventas/50"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/detalle-ventas - crear")
    @WithMockUser(roles = "EMPLEADO")
    void guardarDetalleVenta_returnsCreated() throws Exception {

        when(detalleVentaService.save(any(DetalleVenta.class)))
                .thenAnswer(invocation -> {
                    DetalleVenta detalle = invocation.getArgument(0);
                    detalle.setId(99L);
                    return detalle;
                });

        mockMvc.perform(post("/api/detalle-ventas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDetalle())))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("PUT /api/detalle-ventas/{id} - éxito")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarDetalleVenta_returnsOk() throws Exception {

        when(detalleVentaService.findById(1L))
                .thenReturn(createDetalle());

        when(detalleVentaService.save(any(DetalleVenta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DetalleVenta detalle = createDetalle();
        detalle.setCantidad(5);

        mockMvc.perform(put("/api/detalle-ventas/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detalle)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /api/detalle-ventas/{id} - id inválido")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarDetalleVenta_invalidId_returns400() throws Exception {

        mockMvc.perform(put("/api/detalle-ventas/0")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDetalle())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/detalle-ventas/{id} - no encontrado")
    @WithMockUser(roles = "EMPLEADO")
    void actualizarDetalleVenta_notFound_returns404() throws Exception {

        when(detalleVentaService.findById(100L))
                .thenReturn(null);

        mockMvc.perform(put("/api/detalle-ventas/100")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDetalle())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/detalle-ventas/{id} - éxito")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarDetalleVenta_returnsNoContent() throws Exception {

        when(detalleVentaService.findById(1L))
                .thenReturn(createDetalle());

        doNothing().when(detalleVentaService).deleteById(1L);

        mockMvc.perform(delete("/api/detalle-ventas/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(detalleVentaService).deleteById(1L);
    }

    @Test
    @DisplayName("DELETE /api/detalle-ventas/{id} - id inválido")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarDetalleVenta_invalidId_returns400() throws Exception {

        mockMvc.perform(delete("/api/detalle-ventas/0")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/detalle-ventas/{id} - no encontrado")
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarDetalleVenta_notFound_returns404() throws Exception {

        when(detalleVentaService.findById(99L))
                .thenReturn(null);

        mockMvc.perform(delete("/api/detalle-ventas/99")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

}