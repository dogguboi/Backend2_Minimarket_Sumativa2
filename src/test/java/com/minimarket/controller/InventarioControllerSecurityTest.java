package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Inventario;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.InventarioService;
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
 * Verifica que el registro y la modificación de movimientos de inventario
 * ("entradas" y "salidas") solo puedan ser realizados por usuarios con permiso
 * (rol ADMIN o CAJERO), según lo solicitado en el caso "Minimarket Plus":
 * "verifica que se puedan registrar correctamente los movimientos de entrada
 * y salida, solo si el usuario tiene permiso".
 */
@WebMvcTest(InventarioController.class)
@Import(SecurityConfig.class)
class InventarioControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventarioService inventarioService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Inventario movimientoDeEjemplo() {
        Inventario inventario = new Inventario();
        inventario.setId(1L);
        inventario.setCantidad(10);
        inventario.setTipoMovimiento("Entrada");
        inventario.setFechaMovimiento(new Date());
        return inventario;
    }

    @Test
    void registrarMovimiento_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void registrarMovimiento_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDeEjemplo())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void registrarMovimiento_comoCajero_debeRetornar200() throws Exception {
        when(inventarioService.save(any(Inventario.class))).thenReturn(movimientoDeEjemplo());

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void registrarMovimiento_comoAdmin_debeRetornar200() throws Exception {
        when(inventarioService.save(any(Inventario.class))).thenReturn(movimientoDeEjemplo());

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarMovimiento_comoAdmin_debeRetornar204() throws Exception {
        when(inventarioService.findById(anyLong())).thenReturn(movimientoDeEjemplo());

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void eliminarMovimiento_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void listarMovimientos_comoUsuarioAutenticadoCualquiera_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void registrarMovimiento_conDatosInvalidos_comoAdmin_debeRetornar400() throws Exception {
        // Aunque el rol tiene permiso, la lógica de negocio (InventarioServiceImpl)
        // rechaza un movimiento mal formado; el GlobalExceptionHandler debe
        // traducir esa validación a 400, no a un 500 genérico.
        when(inventarioService.save(any(Inventario.class)))
                .thenThrow(new IllegalArgumentException("El movimiento de inventario debe estar asociado a un producto existente."));

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDeEjemplo())))
                .andExpect(status().isBadRequest());
    }
}
