package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Producto;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que la edición de productos (POST/PUT/DELETE) quede restringida
 * exclusivamente al rol ADMIN, según lo solicitado en el caso "Minimarket Plus":
 * "valida que solo usuarios autenticados con rol de administrador puedan
 * modificar los datos de un producto".
 */
@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
class ProductoControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductoService productoService;

    // Se mockea porque SecurityConfig la requiere como dependencia, aunque
    // @WithMockUser no la invoca realmente (construye el Authentication directo).
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Producto productoDeEjemplo() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Pan de molde");
        producto.setPrecio(1500.0);
        producto.setStock(20);
        return producto;
    }

    @Test
    void actualizarProducto_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void actualizarProducto_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CAJERO)
    void actualizarProducto_comoCajero_debeRetornar403() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void actualizarProducto_comoAdmin_debeRetornar200() throws Exception {
        when(productoService.findById(anyLong())).thenReturn(productoDeEjemplo());
        when(productoService.save(any(Producto.class))).thenReturn(productoDeEjemplo());

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarProducto_comoAdmin_debeRetornar204() throws Exception {
        when(productoService.findById(anyLong())).thenReturn(productoDeEjemplo());

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void eliminarProducto_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void listarProductos_comoUsuarioAutenticadoCualquiera_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void crearProducto_comoAdmin_debeRetornar200() throws Exception {
        when(productoService.save(any(Producto.class))).thenReturn(productoDeEjemplo());

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void crearProducto_comoCliente_debeRetornar403() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoDeEjemplo())))
                .andExpect(status().isForbidden());
    }
}
