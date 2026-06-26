package com.minimarket.security.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.CustomUserDetails;
import com.minimarket.security.model.RolNombre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Prueba el comportamiento del sistema frente a intentos de autenticación
 * válidos y no válidos, tal como lo pide el caso "Minimarket Plus" para la
 * entidad Usuario.
 * <p>
 * Se utiliza Mockito para simular el {@link UsuarioRepository} y aislar la
 * lógica de {@link CustomUserDetailsService} de la capa de persistencia real.
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Usuario usuarioAdmin;

    @BeforeEach
    void setUp() {
        usuarioAdmin = new Usuario();
        usuarioAdmin.setId(1L);
        usuarioAdmin.setUsername("admin");
        usuarioAdmin.setPassword("$2a$10$hashSimuladoDeContrasena");
        usuarioAdmin.setRoles(Set.of(new Rol(RolNombre.ADMIN)));
    }

    @Test
    void loadUserByUsername_conUsuarioExistente_debeRetornarUserDetailsConSusRoles() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertTrue(userDetails instanceof CustomUserDetails);
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(RolNombre.ADMIN)));
    }

    @Test
    void loadUserByUsername_conUsuarioInexistente_debeLanzarUsernameNotFoundException() {
        when(usuarioRepository.findByUsername("usuarioQueNoExiste")).thenReturn(Optional.empty());

        UsernameNotFoundException excepcion = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("usuarioQueNoExiste")
        );
        assertTrue(excepcion.getMessage().contains("usuarioQueNoExiste"));
    }

    @Test
    void loadUserByUsername_debePropagarLaContrasenaEncriptadaSinExponerlaEnTextoPlano() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        // La contraseña que recibe Spring Security debe ser el hash almacenado,
        // nunca un valor en texto plano distinto al persistido.
        assertEquals(usuarioAdmin.getPassword(), userDetails.getPassword());
        assertNotEquals("admin123", userDetails.getPassword());
    }

    @Test
    void cuentaDelUsuario_debeEstarHabilitadaYNoExpirada() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
    }
}
