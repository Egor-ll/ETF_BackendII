package com.minimarket.security;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaSecurityTest {

    @InjectMocks
    private VentaServiceImpl ventaService;

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    private Venta venta;
    private Usuario usuario;
    private Producto producto;
    private DetalleVenta detalle;

    @BeforeEach
    void setUp() {
        // Usuario mínimo requerido por la validación
        usuario = new Usuario();
        usuario.setId(1L);

        // Producto con stock y precio suficientes
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("ProductoTest");
        producto.setPrecio(100.0);
        producto.setStock(10);

        // Detalle real (no mock) con producto y cantidad >= 1
        detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(2); // cantidad <= stock (10) para pasar validación

        // Venta con usuario, fecha y lista de detalles no vacía
        venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        venta.setDetalles(singletonList(detalle));
    }

    @Test
    @DisplayName("findAll - Debería retornar una lista de ventas")
    void findAll_deberiaRetornarListaDeVentas() {
        when(ventaRepository.findAll()).thenReturn(singletonList(venta));

        var resultado = ventaService.findAll();

        assertNotNull(resultado, "La lista no debe ser null");
        assertFalse(resultado.isEmpty(), "La lista no debe estar vacía");
        assertEquals(1, resultado.size(), "Debe retornar exactamente 1 elemento");
        verify(ventaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("save - Debería validar usuario, producto y stock y guardar la venta")
    void save_deberiaGuardarCorrectamente() {
        // Simular que el usuario existe
        when(usuarioRepository.findById(eq(usuario.getId()))).thenReturn(Optional.of(usuario));
        // Simular que el producto existe
        when(productoRepository.findById(eq(producto.getId()))).thenReturn(Optional.of(producto));
        // Simular el guardado
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Venta resultado = ventaService.save(venta);

        // Assert
        assertNotNull(resultado, "La venta guardada no debe ser null");
        // Verificar que se haya consultado usuario y producto y que se haya guardado la venta
        verify(usuarioRepository, times(1)).findById(eq(usuario.getId()));
        verify(productoRepository, times(1)).findById(eq(producto.getId()));
        verify(ventaRepository, times(1)).save(any(Venta.class));

        // Además, comprobar que el stock del producto se actualizó correctamente
        assertEquals(8, producto.getStock(), "El stock del producto debe haberse reducido en la cantidad vendida (10 - 2 = 8)");
    }
}