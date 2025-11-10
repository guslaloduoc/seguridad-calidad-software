package com.duoc.seguridad_calidad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para validar:
 * - Rutas públicas accesibles sin autenticación
 * - Rutas privadas protegidas con redirección a login
 * - Headers de seguridad presentes en las respuestas
 * - Login funcional con usuarios configurados
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("Pruebas de Seguridad y Rutas")
class SecurityAndRoutesTests {

    @Autowired
    private MockMvc mockMvc;

    // ==========================================
    // PRUEBAS DE RUTAS PÚBLICAS
    // ==========================================

    @Test
    @DisplayName("GET /recetas debe ser accesible sin autenticación (200)")
    void testRecetasPublica() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(view().name("recetas"));
    }

    @Test
    @DisplayName("GET /buscar debe ser accesible sin autenticación (200)")
    void testBuscarPublica() throws Exception {
        mockMvc.perform(get("/buscar"))
            .andExpect(status().isOk())
            .andExpect(view().name("buscar"));
    }

    @Test
    @DisplayName("GET / debe redirigir a /recetas")
    void testRaizRedirige() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/recetas"));
    }

    @Test
    @DisplayName("GET /login debe ser accesible sin autenticación (200)")
    void testLoginPublica() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"));
    }

    @Test
    @DisplayName("GET /css/styles.css debe ser accesible (recurso estático)")
    void testRecursosEstaticosPublicos() throws Exception {
        mockMvc.perform(get("/css/styles.css"))
            .andExpect(status().isOk());
    }

    // ==========================================
    // PRUEBAS DE RUTAS PRIVADAS
    // ==========================================

    @Test
    @DisplayName("GET /recetas/1 sin autenticación debe redirigir a /login (302)")
    void testDetallePrivadaSinAuth() throws Exception {
        mockMvc.perform(get("/recetas/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "chef@demo.cl", roles = {"USER"})
    @DisplayName("GET /recetas/1 autenticado debe ser accesible (200 o 3xx si no existe)")
    void testDetallePrivadaConAuth() throws Exception {
        // La receta puede no existir en la BD durante el test,
        // pero si existe debe devolver 200, si no existe, redirige
        mockMvc.perform(get("/recetas/1"))
            .andExpect(status().isOk());
    }

    // ==========================================
    // PRUEBAS DE LOGIN
    // ==========================================

    @Test
    @DisplayName("Login con credenciales válidas debe redirigir a /recetas")
    void testLoginExitoso() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("chef@demo.cl")
                .password("P4ssw0rd!"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/recetas"));
    }

    @Test
    @DisplayName("Login con credenciales inválidas debe redirigir a /login?error")
    void testLoginFallido() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("usuario_incorrecto@demo.cl")
                .password("password_incorrecto"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));
    }

    // ==========================================
    // PRUEBAS DE HEADERS DE SEGURIDAD
    // ==========================================

    @Test
    @DisplayName("Las respuestas deben incluir X-Content-Type-Options: nosniff")
    void testHeaderXContentTypeOptions() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    @DisplayName("Las respuestas deben incluir X-Frame-Options: DENY")
    void testHeaderXFrameOptions() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @Test
    @DisplayName("Las respuestas deben incluir Content-Security-Policy")
    void testHeaderCSP() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(header().exists("Content-Security-Policy"));
    }

    @Test
    @DisplayName("Las respuestas deben incluir Referrer-Policy: same-origin")
    void testHeaderReferrerPolicy() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(header().string("Referrer-Policy", "same-origin"));
    }

    @Test
    @DisplayName("Las respuestas deben incluir Permissions-Policy")
    void testHeaderPermissionsPolicy() throws Exception {
        mockMvc.perform(get("/recetas"))
            .andExpect(status().isOk())
            .andExpect(header().exists("Permissions-Policy"));
    }

    // ==========================================
    // PRUEBAS DE BÚSQUEDA
    // ==========================================

    @Test
    @DisplayName("GET /buscar con parámetros debe funcionar sin autenticación")
    void testBuscarConParametros() throws Exception {
        mockMvc.perform(get("/buscar")
                .param("nombre", "empanada")
                .param("tipo", "Plato Principal"))
            .andExpect(status().isOk())
            .andExpect(view().name("buscar"))
            .andExpect(model().attributeExists("resultados"));
    }

    // ==========================================
    // PRUEBAS DE USUARIOS MÚLTIPLES
    // ==========================================

    @Test
    @WithMockUser(username = "admin@demo.cl", roles = {"ADMIN"})
    @DisplayName("Usuario ADMIN debe poder acceder a rutas privadas")
    void testAdminAccesoPrivado() throws Exception {
        mockMvc.perform(get("/recetas/1"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "invitado@demo.cl", roles = {"USER"})
    @DisplayName("Usuario INVITADO debe poder acceder a rutas privadas")
    void testInvitadoAccesoPrivado() throws Exception {
        mockMvc.perform(get("/recetas/1"))
            .andExpect(status().isOk());
    }

    // ==========================================
    // PRUEBAS DE FLYWAY Y BASE DE DATOS
    // ==========================================

    @Test
    @DisplayName("La aplicación debe arrancar correctamente con Flyway en perfil dev")
    void testAplicacionArrancaConFlyway() {
        // Si llegamos aquí, Flyway ejecutó las migraciones correctamente
        // y la aplicación arrancó sin errores
        assert true;
    }
}
