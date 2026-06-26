package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class UsuarioTest {

    @Test
    public void testCrearUsuario() {
        // Crear roles para el usuario
        Set<Rol> roles = Set.of(new Rol("ADMIN"));

        // Crear usuario con valores iniciales
        Usuario usuario = new Usuario();
        usuario.setUsername("adminUser");
        usuario.setPassword("securePassword123");
        usuario.setRoles(roles);

        // Verificar que el usuario se creó correctamente
        assertNotNull(usuario);
        assertEquals("adminUser", usuario.getUsername());
        assertEquals("securePassword123", usuario.getPassword());
        assertEquals(1, usuario.getRoles().size());
        assertTrue(usuario.getRoles().stream().anyMatch(role -> role.getNombre().equals("ADMIN")));
    }

    @Test
    public void testEquals() {
        // Crear dos usuarios con los mismos valores
        Usuario usuario1 = new Usuario();
        usuario1.setId(1L);
        usuario1.setUsername("adminUser");
        usuario1.setPassword("securePassword123");

        Usuario usuario2 = new Usuario();
        usuario2.setId(1L);
        usuario2.setUsername("adminUser");
        usuario2.setPassword("securePassword123");

        // Verificar que los dos usuarios son iguales
        assertEquals(usuario1.getId(), usuario2.getId());
        assertEquals(usuario1.getUsername(), usuario2.getUsername());
        assertEquals(usuario1.getPassword(), usuario2.getPassword());
    }

    @Test
    public void testAgregarRoles() {
        // Crear usuario sin roles
        Usuario usuario = new Usuario();
        usuario.setUsername("user1");
        usuario.setPassword("password");

        // Agregar roles
        Rol roleUser = new Rol("USER");
        Rol roleAdmin = new Rol("ADMIN");
        usuario.setRoles(Set.of(roleUser, roleAdmin));

        // Verificar que los roles fueron agregados correctamente
        assertEquals(2, usuario.getRoles().size());
        assertTrue(usuario.getRoles().stream().anyMatch(role -> role.getNombre().equals("USER")));
        assertTrue(usuario.getRoles().stream().anyMatch(role -> role.getNombre().equals("ADMIN")));
    }

    @Test
    public void testRolConstructorVacio_debePermitirInstanciacionPorReflexion() {
        // JPA/Hibernate y Jackson necesitan poder crear un Rol sin argumentos
        // (por reflexión) y completar sus campos después, mediante setters.
        // Antes de este fix, Rol solo tenía constructores con parámetros, lo
        // que provocaba un 400 Bad Request al recibir un Usuario con roles
        // en el cuerpo de una petición JSON (ver UsuarioControllerTest).
        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("ADMIN");

        assertNotNull(rol);
        assertEquals(1L, rol.getId());
        assertEquals("ADMIN", rol.getNombre());
    }

    @Test
    public void testSerializacionJsonDeUsuarioConRoles_debeFuncionarSinErrores() throws Exception {
        // Reproduce, a nivel de entidad, el escenario que falló en
        // UsuarioControllerTest: un Usuario con roles debe poder convertirse
        // a JSON y reconstruirse de vuelta sin lanzar excepciones.
        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

        Usuario original = new Usuario();
        original.setId(1L);
        original.setUsername("cliente1");
        original.setPassword("hashSimulado");
        original.setRoles(Set.of(new Rol("CLIENTE")));

        String json = objectMapper.writeValueAsString(original);
        Usuario reconstruido = objectMapper.readValue(json, Usuario.class);

        assertEquals(original.getUsername(), reconstruido.getUsername());
        assertEquals(1, reconstruido.getRoles().size());
        assertTrue(reconstruido.getRoles().stream().anyMatch(rol -> rol.getNombre().equals("CLIENTE")));
    }
}
