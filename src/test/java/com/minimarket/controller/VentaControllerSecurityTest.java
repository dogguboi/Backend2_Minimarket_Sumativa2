package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.VentaService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que la generación de una venta quede restringida exclusivamente al
 * rol CAJERO, según lo solicitado en el caso "Minimarket Plus": "asegúrate de
 * que solo los cajeros puedan generar ventas".
 */
@WebMvcTest(VentaController.class)
@Import(SecurityConfig.class)
class VentaControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Venta ventaDeEjemplo() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setUsername("cajero1");
        // roles se deja en null intencionalmente para evitar el ciclo
        // Usuario -> Rol -> Usuario al serializar a JSON en la prueba.

        Venta venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        return venta;
    }

    @Test
    void guardarVenta_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void guardarVenta_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaDeEjemplo())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void guardarVenta_comoAdmin_debeRetornar403() throws Exception {
        // Aunque ADMIN tiene privilegios generales, la regla de negocio indica
        // que solo el CAJERO puede generar ventas.
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaDeEjemplo())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void guardarVenta_comoCajero_debeRetornar200() throws Exception {
        when(ventaService.save(any(Venta.class))).thenReturn(ventaDeEjemplo());

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void listarVentas_comoUsuarioAutenticadoCualquiera_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void guardarVenta_sinProductosVendidos_comoCajero_debeRetornar400() throws Exception {
        // Aunque el CAJERO tiene permiso, la lógica de negocio (VentaServiceImpl)
        // rechaza una venta sin productos; el GlobalExceptionHandler debe
        // traducir esa validación a 400, no a un 500 genérico.
        when(ventaService.save(any(Venta.class)))
                .thenThrow(new IllegalArgumentException("La venta debe incluir al menos un producto vendido."));

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ventaDeEjemplo())))
                .andExpect(status().isBadRequest());
    }
}
