package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Verifica que los movimientos de inventario (entradas y salidas) se
 * registren correctamente cuando los datos son válidos, y que se rechacen
 * con un error claro cuando no lo son, según lo solicitado en el caso
 * "Minimarket Plus": "verifica que se puedan registrar correctamente los
 * movimientos de entrada y salida".
 * <p>
 * Estas pruebas son independientes de las de seguridad
 * ({@code InventarioControllerSecurityTest}): aquí se valida la lógica de
 * negocio en sí, no quién tiene permiso para ejecutarla.
 */
@ExtendWith(MockitoExtension.class)
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Arroz 1kg");
        producto.setPrecio(1200.0);
        producto.setStock(50);
    }

    private Inventario movimiento(String tipo, Integer cantidad, Producto producto) {
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(cantidad);
        inventario.setTipoMovimiento(tipo);
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }

    @Test
    void save_movimientoEntradaValido_seRegistraCorrectamente() {
        Inventario entrada = movimiento("Entrada", 20, producto);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario guardado = inventarioService.save(entrada);

        ArgumentCaptor<Inventario> captor = ArgumentCaptor.forClass(Inventario.class);
        verify(inventarioRepository).save(captor.capture());
        assertEquals("Entrada", captor.getValue().getTipoMovimiento());
        assertEquals(producto, captor.getValue().getProducto());
        assertEquals(20, guardado.getCantidad());
    }

    @Test
    void save_movimientoSalidaValido_seRegistraCorrectamente() {
        Inventario salida = movimiento("Salida", 5, producto);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Inventario guardado = inventarioService.save(salida);

        assertEquals("Salida", guardado.getTipoMovimiento());
        verify(inventarioRepository, times(1)).save(salida);
    }

    @Test
    void save_tipoMovimientoEscritoEnMinusculas_seAceptaIgualmente() {
        Inventario entrada = movimiento("entrada", 10, producto);
        when(inventarioRepository.save(any(Inventario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> inventarioService.save(entrada));
        verify(inventarioRepository).save(entrada);
    }

    @Test
    void save_sinProductoAsociado_lanzaExcepcionYNoPersiste() {
        Inventario sinProducto = movimiento("Entrada", 10, null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> inventarioService.save(sinProducto));
        assertTrue(ex.getMessage().contains("producto"));
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void save_conCantidadCeroONegativa_lanzaExcepcionYNoPersiste() {
        Inventario cantidadInvalida = movimiento("Entrada", 0, producto);

        assertThrows(IllegalArgumentException.class, () -> inventarioService.save(cantidadInvalida));
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void save_conTipoMovimientoNoReconocido_lanzaExcepcionYNoPersiste() {
        Inventario tipoInvalido = movimiento("Transferencia", 10, producto);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> inventarioService.save(tipoInvalido));
        assertTrue(ex.getMessage().contains("Entrada") || ex.getMessage().contains("Salida"));
        verify(inventarioRepository, never()).save(any());
    }

    @Test
    void findByProductoId_delegaCorrectamenteAlRepositorio() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(java.util.List.of(movimiento("Entrada", 5, producto)));

        var movimientos = inventarioService.findByProductoId(1L);

        assertEquals(1, movimientos.size());
        verify(inventarioRepository).findByProductoId(1L);
    }
}
