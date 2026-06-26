package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Categoria;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CategoriaService;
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
 * El caso "Minimarket Plus" no pidió restringir la gestión de categorías por
 * rol, por lo que estas pruebas se concentran en que el endpoint exija
 * autenticación y en que el CRUD funcione correctamente, incluyendo el
 * escenario de error de categoría inexistente.
 */
@WebMvcTest(CategoriaController.class)
@Import(SecurityConfig.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoriaService categoriaService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Categoria categoriaDeEjemplo() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Abarrotes");
        return categoria;
    }

    @Test
    void listarCategorias_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void listarCategorias_autenticado_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void guardarCategoria_autenticado_debeRetornar200() throws Exception {
        when(categoriaService.save(any(Categoria.class))).thenReturn(categoriaDeEjemplo());

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    void guardarCategoria_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void obtenerCategoriaPorId_existente_debeRetornar200() throws Exception {
        when(categoriaService.findById(1L)).thenReturn(categoriaDeEjemplo());

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.CLIENTE)
    void obtenerCategoriaPorId_inexistente_debeRetornar404() throws Exception {
        when(categoriaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(get("/api/categorias/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void actualizarCategoria_existente_debeRetornar200() throws Exception {
        when(categoriaService.findById(1L)).thenReturn(categoriaDeEjemplo());
        when(categoriaService.save(any(Categoria.class))).thenReturn(categoriaDeEjemplo());

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void actualizarCategoria_inexistente_debeRetornar404() throws Exception {
        when(categoriaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(put("/api/categorias/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoriaDeEjemplo())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarCategoria_existente_debeRetornar204() throws Exception {
        when(categoriaService.findById(1L)).thenReturn(categoriaDeEjemplo());

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarCategoria_inexistente_debeRetornar404() throws Exception {
        when(categoriaService.findById(anyLong())).thenReturn(null);

        mockMvc.perform(delete("/api/categorias/999"))
                .andExpect(status().isNotFound());
    }
}
