package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.DetalleVentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El caso "Minimarket Plus" no pidió restringir el detalle de ventas por rol
 * (a diferencia de la generación de la venta en sí, reservada a CAJERO), por
 * lo que estas pruebas se concentran en que el endpoint exija autenticación
 * y en que el CRUD funcione correctamente, incluyendo el escenario de error
 * de un detalle inexistente.
 */
@WebMvcTest(DetalleVentaController.class)
@Import(SecurityConfig.class)
class DetalleVentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DetalleVentaService detalleVentaService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private DetalleVenta detalleDeEjemplo() {
        Usuario cajero = new Usuario();
        cajero.setId(2L);
        cajero.setUsername("cajero1");

        Venta venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(cajero);
        venta.setFecha(new Date());
        // venta.setDetalles(...) se deja sin asignar a propósito, para evitar
        // el ciclo Venta -> DetalleVenta -> Venta al serializar en la prueba.

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Pan de molde");
        producto.setPrecio(1500.0);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(1500.0);
        return detalle;
    }

    @Test
    void listarDetalleVentas_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void listarDetalleVentas_autenticado_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void guardarDetalleVenta_autenticado_debeRetornar200() throws Exception {
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleDeEjemplo());

        mockMvc.perform(post("/api/detalle-ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detalleDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    void guardarDetalleVenta_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/detalle-ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detalleDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void obtenerDetalleVentaPorId_existente_debeRetornar200() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalleDeEjemplo());

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void obtenerDetalleVentaPorId_inexistente_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(get("/api/detalle-ventas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void actualizarDetalleVenta_existente_debeRetornar200() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalleDeEjemplo());
        when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleDeEjemplo());

        mockMvc.perform(put("/api/detalle-ventas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detalleDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void actualizarDetalleVenta_inexistente_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(put("/api/detalle-ventas/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(detalleDeEjemplo())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void eliminarDetalleVenta_existente_debeRetornar204() throws Exception {
        when(detalleVentaService.findById(1L)).thenReturn(detalleDeEjemplo());

        mockMvc.perform(delete("/api/detalle-ventas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void eliminarDetalleVenta_inexistente_debeRetornar404() throws Exception {
        when(detalleVentaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(delete("/api/detalle-ventas/999"))
                .andExpect(status().isNotFound());
    }
}
