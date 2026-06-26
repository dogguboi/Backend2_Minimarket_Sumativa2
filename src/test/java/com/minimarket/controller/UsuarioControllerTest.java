package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El comportamiento de autenticación de Usuario (login válido/inválido) ya se
 * valida en {@code CustomUserDetailsServiceTest}. Estas pruebas complementan
 * esa cobertura validando el CRUD del propio {@code UsuarioController}: que
 * exija autenticación como el resto de la API, y que funcione correctamente
 * en sus escenarios de éxito y de error (usuario inexistente).
 */
@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Usuario usuarioDeEjemplo() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");
        usuario.setPassword("$2a$10$hashSimuladoDeContrasena");
        usuario.setRoles(Set.of(new Rol(RolNombre.CLIENTE)));
        return usuario;
    }

    @Test
    void listarUsuarios_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void listarUsuarios_autenticado_debeRetornar200() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void guardarUsuario_autenticado_debeRetornar200() throws Exception {
        when(usuarioService.save(any(Usuario.class))).thenReturn(usuarioDeEjemplo());

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    void guardarUsuario_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDeEjemplo())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void obtenerUsuarioPorId_existente_debeRetornar200() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuarioDeEjemplo()));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void obtenerUsuarioPorId_inexistente_debeRetornar404() throws Exception {
        when(usuarioService.findById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void actualizarUsuario_existente_debeRetornar200() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuarioDeEjemplo()));
        when(usuarioService.save(any(Usuario.class))).thenReturn(usuarioDeEjemplo());

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDeEjemplo())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void actualizarUsuario_inexistente_debeRetornar404() throws Exception {
        when(usuarioService.findById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usuarioDeEjemplo())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarUsuario_existente_debeRetornar204() throws Exception {
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuarioDeEjemplo()));

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = RolNombre.ADMIN)
    void eliminarUsuario_inexistente_debeRetornar404() throws Exception {
        when(usuarioService.findById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/usuarios/999"))
                .andExpect(status().isNotFound());
    }
}
