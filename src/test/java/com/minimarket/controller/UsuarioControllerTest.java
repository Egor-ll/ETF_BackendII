package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minimarket.assembler.UsuarioModelAssembler;
import com.minimarket.entity.Usuario;
import com.minimarket.security.filter.JwtAuthenticationFilter;
import com.minimarket.security.util.JwtUtil;
import com.minimarket.service.UsuarioService;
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

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = UsuarioController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        })
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private UsuarioModelAssembler assembler;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {

        when(assembler.toModel(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    return EntityModel.of(usuario);
                });
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void listarUsuarios_returnsList() throws Exception {

        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("admin");

        when(usuarioService.findAll()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());

        verify(usuarioService).findAll();
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerUsuarioPorId_found() throws Exception {

        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("juan");

        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(u));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk());

        verify(usuarioService).findById(1L);
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerUsuarioPorId_notFound() throws Exception {

        when(usuarioService.findById(2L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/2"))
                .andExpect(status().isNotFound());

        verify(usuarioService).findById(2L);
    }

    @Test
    @WithMockUser(roles = "EMPLEADO")
    void obtenerUsuarioPorId_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(get("/api/usuarios/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("El id del usuario debe ser válido")));

        verify(usuarioService, never()).findById(anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void guardarUsuario_returnsCreated() throws Exception {

        ObjectNode json = buildUsuarioJson("  juan  ", "12345678", "ADMINISTRADOR");

        when(usuarioService.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(json)))
                .andExpect(status().isCreated());

        verify(usuarioService).save(any(Usuario.class));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void actualizarUsuario_found_updatesAndReturnsOk() throws Exception {

        ObjectNode json = buildUsuarioJson("  maria  ", "12345678", "ADMINISTRADOR");

        Usuario existente = new Usuario();
        existente.setId(5L);

        when(usuarioService.findById(5L))
                .thenReturn(Optional.of(existente));

        when(usuarioService.save(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    usuario.setId(5L);
                    return usuario;
                });

        mockMvc.perform(put("/api/usuarios/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(json)))
                .andExpect(status().isOk());

        verify(usuarioService).findById(5L);
        verify(usuarioService).save(any(Usuario.class));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void actualizarUsuario_invalidId_returnsBadRequest() throws Exception {

        ObjectNode json = buildUsuarioJson("test", "12345678", "ADMINISTRADOR");

        mockMvc.perform(put("/api/usuarios/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(json)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("El id del usuario debe ser válido")));

        verify(usuarioService, never()).findById(anyLong());
        verify(usuarioService, never()).save(any());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void actualizarUsuario_notFound_returns404() throws Exception {

        ObjectNode json = buildUsuarioJson("test", "12345678", "ADMINISTRADOR");

        when(usuarioService.findById(10L))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(json)))
                .andExpect(status().isNotFound());

        verify(usuarioService).findById(10L);
        verify(usuarioService, never()).save(any());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarUsuario_found_returnsNoContent() throws Exception {

        Usuario u = new Usuario();
        u.setId(1L);

        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(u));

        doNothing().when(usuarioService).deleteById(1L);

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());

        verify(usuarioService).deleteById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarUsuario_notFound_returns404() throws Exception {

        when(usuarioService.findById(99L))
                .thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/usuarios/99"))
                .andExpect(status().isNotFound());

        verify(usuarioService, never()).deleteById(anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void eliminarUsuario_invalidId_returnsBadRequest() throws Exception {

        mockMvc.perform(delete("/api/usuarios/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("El id del usuario debe ser válido")));

        verify(usuarioService, never()).findById(anyLong());
        verify(usuarioService, never()).deleteById(anyLong());
    }

    private ObjectNode buildUsuarioJson(String username, String password, String rolNombre) {

        ObjectNode userJson = objectMapper.createObjectNode();
        userJson.put("username", username == null ? null : username.trim());
        userJson.put("password", password);

        ArrayNode roles = userJson.putArray("roles");
        ObjectNode rol = objectMapper.createObjectNode();
        rol.put("nombre", rolNombre);
        roles.add(rol);

        return userJson;
    }
}