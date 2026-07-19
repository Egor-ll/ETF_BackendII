package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minimarket.assembler.VentaModelAssembler;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.filter.JwtAuthenticationFilter;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VentaController.class, excludeAutoConfiguration = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class
})
@AutoConfigureMockMvc(addFilters = false)
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private VentaModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {

        when(assembler.toModel(any(Venta.class)))
                .thenAnswer(invocation -> {
                    Venta venta = invocation.getArgument(0);
                    return EntityModel.of(venta);
                });
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void listarVentas_returnsList() throws Exception {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.findAll())
                .thenReturn(List.of(venta));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk());

        verify(ventaService).findAll();
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerVentaPorId_found() throws Exception {

        Venta venta = new Venta();
        venta.setId(10L);

        when(ventaService.findById(10L))
                .thenReturn(venta);

        mockMvc.perform(get("/api/ventas/10"))
                .andExpect(status().isOk());

        verify(ventaService).findById(10L);
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerVentaPorId_notFound() throws Exception {

        when(ventaService.findById(99L))
                .thenReturn(null);

        mockMvc.perform(get("/api/ventas/99"))
                .andExpect(status().isNotFound());

        verify(ventaService).findById(99L);
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerVentaPorId_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/ventas/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El id de la venta debe ser válido"));
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void crearVenta_valid_returnsCreated() throws Exception {

        ObjectNode ventaJson = objectMapper.createObjectNode();

        ObjectNode usuarioNode = objectMapper.createObjectNode();
        usuarioNode.put("id", 2L);
        ventaJson.set("usuario", usuarioNode);
        ventaJson.put("fecha", System.currentTimeMillis());

        ArrayNode detalles = ventaJson.putArray("detalles");

        ObjectNode detalle = objectMapper.createObjectNode();

        ObjectNode producto = objectMapper.createObjectNode();
        producto.put("id", 3L);

        detalle.set("producto", producto);
        detalle.put("cantidad", 2);
        detalle.put("precio", 5.5);

        detalles.add(detalle);

        Venta venta = new Venta();
        venta.setId(99L);

        Usuario usuario = new Usuario();
        usuario.setId(2L);

        venta.setUsuario(usuario);
        venta.setFecha(new Date());

        List<DetalleVenta> lista = new ArrayList<>();

        DetalleVenta dv = new DetalleVenta();

        Producto p = new Producto();
        p.setId(3L);
        p.setPrecio(5.5);

        dv.setProducto(p);
        dv.setCantidad(2);
        dv.setPrecio(5.5);

        lista.add(dv);

        venta.setDetalles(lista);

        when(ventaService.save(any(Venta.class)))
                .thenReturn(venta);

        mockMvc.perform(post("/api/ventas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(ventaJson)))
                .andExpect(status().isCreated());

        verify(ventaService).save(any(Venta.class));
    }

}