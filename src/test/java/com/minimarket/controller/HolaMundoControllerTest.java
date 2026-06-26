package com.minimarket.controller;

import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que la ruta pública {@code /public/hola} sea accesible sin
 * autenticación, confirmando la regla {@code .requestMatchers("/public/**").permitAll()}
 * de {@link SecurityConfig}, en contraste con el resto de la API que exige
 * autenticación.
 */
@WebMvcTest(HolaMundoController.class)
@Import(SecurityConfig.class)
class HolaMundoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void holaMundo_sinAutenticacion_debeRetornar200() throws Exception {
        mockMvc.perform(get("/public/hola"))
                .andExpect(status().isOk())
                .andExpect(content().string("¡Hola Mundo!"));
    }
}
