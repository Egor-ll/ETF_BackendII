package com.minimarket.security.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {

        Rol rol = new Rol();
        rol.setNombre("CLIENTE");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("usuario");
        usuario.setPassword("password123");
        usuario.setRoles(Set.of(rol));
    }

    @Test
    @DisplayName("Debe cargar un usuario correctamente")
    void loadUserByUsername_ok() {

        when(usuarioRepository.findByUsername("usuario"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado =
                customUserDetailsService.loadUserByUsername("usuario");

        assertNotNull(resultado);
        assertInstanceOf(CustomUserDetails.class, resultado);
        assertEquals("usuario", resultado.getUsername());
        assertEquals("password123", resultado.getPassword());
        assertEquals(1, resultado.getAuthorities().size());

        verify(usuarioRepository).findByUsername("usuario");
    }

    @Test
    @DisplayName("Debe eliminar espacios del username")
    void loadUserByUsername_trim() {

        when(usuarioRepository.findByUsername("usuario"))
                .thenReturn(Optional.of(usuario));

        UserDetails resultado =
                customUserDetailsService.loadUserByUsername("   usuario   ");

        assertEquals("usuario", resultado.getUsername());

        verify(usuarioRepository).findByUsername("usuario");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando username es null")
    void loadUserByUsername_null() {

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername(null));

        verify(usuarioRepository, never()).findByUsername(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando username está vacío")
    void loadUserByUsername_blank() {

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("   "));

        verify(usuarioRepository, never()).findByUsername(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el usuario no existe")
    void loadUserByUsername_notFound() {

        when(usuarioRepository.findByUsername("usuario"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("usuario"));

        verify(usuarioRepository).findByUsername("usuario");
    }
}