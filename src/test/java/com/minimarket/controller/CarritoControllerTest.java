package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CarritoService;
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
 * El caso "Minimarket Plus" no pidió restringir el carrito por rol (a diferencia
 * de Producto, Inventario y Venta), por lo que estas pruebas se concentran en:
 * (1) que el endpoint exija autenticación, como el resto de la API, y (2) que
 * el CRUD funcione correctamente, incluyendo los escenarios de error (recurso
 * inexistente). Esto amplía la cobertura del paquete {@code controller} sin
 * inventar reglas de negocio que el caso no solicitó.
 */
@WebMvcTest(CarritoController.class)
@Import(SecurityConfig.class)
class CarritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CarritoService carritoService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Carrito carritoDeEjemplo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Pan de molde");
        producto.setPrecio(1500.0);
        producto.setStock(20);

        Carrito carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(2);
        return carrito;
    }

    @Test
    void listarCarrito_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void listarCarrito_autenticado_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void agregarProductoAlCarrito_autenticado_debeRetornar200() throws Exception {
        when(carritoService.save(any(Carrito.class))).thenReturn(carritoDeEjemplo());

        mockMvc.perform(post("/api/carrito")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carritoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    void agregarProductoAlCarrito_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/carrito")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carritoDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void obtenerCarritoPorId_existente_debeRetornar200() throws Exception {
        when(carritoService.findById(1L)).thenReturn(carritoDeEjemplo());

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void obtenerCarritoPorId_inexistente_debeRetornar404() throws Exception {
        when(carritoService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(get("/api/carrito/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void actualizarCarrito_existente_debeRetornar200() throws Exception {
        when(carritoService.findById(1L)).thenReturn(carritoDeEjemplo());
        when(carritoService.save(any(Carrito.class))).thenReturn(carritoDeEjemplo());

        mockMvc.perform(put("/api/carrito/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carritoDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void actualizarCarrito_inexistente_debeRetornar404() throws Exception {
        when(carritoService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(put("/api/carrito/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carritoDeEjemplo())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void eliminarCarrito_existente_debeRetornar204() throws Exception {
        when(carritoService.findById(1L)).thenReturn(carritoDeEjemplo());

        mockMvc.perform(delete("/api/carrito/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void eliminarCarrito_inexistente_debeRetornar404() throws Exception {
        when(carritoService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(delete("/api/carrito/999"))
                .andExpect(status().isNotFound());
    }
}
