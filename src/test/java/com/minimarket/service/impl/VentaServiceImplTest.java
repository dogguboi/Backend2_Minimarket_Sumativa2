package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Verifica que, al generar una venta, esta refleje correctamente los
 * productos vendidos (cada {@code DetalleVenta} queda asociado a su venta y
 * a un producto válido, con cantidad y precio correctos), y que se rechace
 * con un error claro cuando los datos no son válidos, según lo solicitado en
 * el caso "Minimarket Plus": "asegúrate de que [...] las mismas reflejen
 * correctamente los productos vendidos".
 * <p>
 * Estas pruebas son independientes de las de seguridad
 * ({@code VentaControllerSecurityTest}): aquí se valida la lógica de negocio
 * en sí, no quién tiene permiso para ejecutarla.
 */
@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Producto pan;
    private Producto leche;
    private Usuario cajero;

    @BeforeEach
    void setUp() {
        pan = new Producto();
        pan.setId(1L);
        pan.setNombre("Pan de molde");
        pan.setPrecio(1500.0);
        pan.setStock(20);

        leche = new Producto();
        leche.setId(2L);
        leche.setNombre("Leche 1L");
        leche.setPrecio(1100.0);
        leche.setStock(30);

        cajero = new Usuario();
        cajero.setId(2L);
        cajero.setUsername("cajero1");
    }

    private DetalleVenta detalle(Producto producto, Integer cantidad, Double precio) {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecio(precio);
        return detalle;
    }

    private Venta ventaConDetalles(List<DetalleVenta> detalles) {
        Venta venta = new Venta();
        venta.setUsuario(cajero);
        venta.setFecha(new Date());
        venta.setDetalles(detalles);
        return venta;
    }

    @Test
    void save_ventaConDosProductos_reflejaCorrectamenteLosProductosVendidos() {
        DetalleVenta detallePan = detalle(pan, 2, 1500.0);
        DetalleVenta detalleLeche = detalle(leche, 3, 1100.0);
        Venta venta = ventaConDetalles(new ArrayList<>(List.of(detallePan, detalleLeche)));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Venta guardada = ventaService.save(venta);

        // Cada detalle debe quedar correctamente asociado a la venta (relación bidireccional)
        assertSame(guardada, detallePan.getVenta());
        assertSame(guardada, detalleLeche.getVenta());
        // Y debe seguir reflejando el producto, cantidad y precio originales
        assertEquals(2, guardada.getDetalles().size());
        assertEquals(pan, guardada.getDetalles().get(0).getProducto());
        assertEquals(2, guardada.getDetalles().get(0).getCantidad());
        assertEquals(leche, guardada.getDetalles().get(1).getProducto());
        assertEquals(3, guardada.getDetalles().get(1).getCantidad());

        ArgumentCaptor<Venta> captor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).save(captor.capture());
        assertEquals(2, captor.getValue().getDetalles().size());
    }

    @Test
    void save_ventaSinProductos_lanzaExcepcionYNoPersiste() {
        Venta ventaVacia = ventaConDetalles(new ArrayList<>());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.save(ventaVacia));
        assertTrue(ex.getMessage().toLowerCase().contains("producto"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void save_ventaConDetallesNulos_lanzaExcepcionYNoPersiste() {
        Venta ventaSinDetalles = ventaConDetalles(null);

        assertThrows(IllegalArgumentException.class, () -> ventaService.save(ventaSinDetalles));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void save_detalleConProductoNulo_lanzaExcepcionYNoPersiste() {
        DetalleVenta detalleSinProducto = detalle(null, 1, 1000.0);
        Venta venta = ventaConDetalles(new ArrayList<>(List.of(detalleSinProducto)));

        assertThrows(IllegalArgumentException.class, () -> ventaService.save(venta));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void save_detalleConCantidadInvalida_lanzaExcepcionYNoPersiste() {
        DetalleVenta detalleCantidadInvalida = detalle(pan, 0, 1500.0);
        Venta venta = ventaConDetalles(new ArrayList<>(List.of(detalleCantidadInvalida)));

        assertThrows(IllegalArgumentException.class, () -> ventaService.save(venta));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void save_detalleConPrecioNegativo_lanzaExcepcionYNoPersiste() {
        DetalleVenta detallePrecioNegativo = detalle(pan, 1, -500.0);
        Venta venta = ventaConDetalles(new ArrayList<>(List.of(detallePrecioNegativo)));

        assertThrows(IllegalArgumentException.class, () -> ventaService.save(venta));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void findByUsuarioId_delegaCorrectamenteAlRepositorio() {
        Venta venta = ventaConDetalles(new ArrayList<>(List.of(detalle(pan, 1, 1500.0))));
        when(ventaRepository.findByUsuarioId(2L)).thenReturn(List.of(venta));

        List<Venta> ventas = ventaService.findByUsuarioId(2L);

        assertEquals(1, ventas.size());
        verify(ventaRepository).findByUsuarioId(2L);
    }
}
