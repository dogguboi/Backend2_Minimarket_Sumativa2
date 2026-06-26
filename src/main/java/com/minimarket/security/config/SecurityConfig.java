package com.minimarket.security.config;

import com.minimarket.security.model.RolNombre;
import com.minimarket.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuración de autenticación y control de acceso del backend de
 * "Minimarket Plus".
 * <p>
 * Reglas de autorización por rol (Semana 6):
 * <ul>
 *   <li><b>Productos</b>: la edición (crear/actualizar/eliminar) queda restringida
 *       exclusivamente al rol {@code ADMIN}. La consulta queda disponible para
 *       cualquier usuario autenticado.</li>
 *   <li><b>Inventario</b>: el registro y modificación de movimientos requiere
 *       el rol {@code ADMIN} o {@code CAJERO}.</li>
 *   <li><b>Ventas</b>: la generación de una venta queda restringida exclusivamente
 *       al rol {@code CAJERO}.</li>
 * </ul>
 * Se utiliza {@code hasAuthority(...)} (y no {@code hasRole(...)}) porque
 * {@link com.minimarket.security.model.CustomUserDetails} expone los roles del
 * usuario como authorities "planas" (sin el prefijo {@code ROLE_}).
 */
@Configuration
@EnableMethodSecurity // habilita @PreAuthorize / @PostAuthorize en los servicios si se requieren a futuro
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Deshabilita CSRF con la nueva sintaxis
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll() // Permitir acceso público
                        .requestMatchers("/h2-console/**").permitAll() // Consola H2 (solo entorno de pruebas/dev)

                        // --- Productos: solo ADMIN puede crear, modificar o eliminar ---
                        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasAuthority(RolNombre.ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasAuthority(RolNombre.ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAuthority(RolNombre.ADMIN)

                        // --- Inventario: ADMIN o CAJERO pueden registrar/modificar/eliminar movimientos ---
                        .requestMatchers(HttpMethod.POST, "/api/inventario/**").hasAnyAuthority(RolNombre.ADMIN, RolNombre.CAJERO)
                        .requestMatchers(HttpMethod.PUT, "/api/inventario/**").hasAnyAuthority(RolNombre.ADMIN, RolNombre.CAJERO)
                        .requestMatchers(HttpMethod.DELETE, "/api/inventario/**").hasAnyAuthority(RolNombre.ADMIN, RolNombre.CAJERO)

                        // --- Ventas: solo CAJERO puede generar una venta ---
                        .requestMatchers(HttpMethod.POST, "/api/ventas/**").hasAuthority(RolNombre.CAJERO)

                        .anyRequest().authenticated() // Requiere autenticación para el resto
                )
                // Para las rutas de la API REST devolvemos 401 (en vez de un redirect a /login)
                // cuando no hay credenciales válidas, y 403 cuando el usuario autenticado no
                // tiene el rol requerido (comportamiento por defecto de Spring Security).
                .exceptionHandling(handling -> handling
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                new AntPathRequestMatcher("/api/**")
                        )
                )
                // Autenticación HTTP Basic: útil para probar la API con curl/Postman
                // sin depender de una sesión de formulario.
                .httpBasic(Customizer.withDefaults())
                .formLogin(form -> form
                        .defaultSuccessUrl("/public/hola", true) // Redirigir después del login
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/public/hola")
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Configuración de encriptación de contraseñas
    }
}
