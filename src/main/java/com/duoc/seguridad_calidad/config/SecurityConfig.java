package com.duoc.seguridad_calidad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Configuración de seguridad de Spring Security.
 * Define:
 * - Rutas públicas y privadas
 * - Usuarios en memoria con contraseñas encriptadas (BCrypt)
 * - Headers de seguridad (CSP, X-Frame-Options, etc.)
 * - CSRF habilitado
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configuración principal de seguridad HTTP.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Configuración de autorización de rutas
            .authorizeHttpRequests(authorize -> authorize
                // Rutas públicas (accesibles sin autenticación)
                .requestMatchers("/", "/recetas", "/buscar", "/login", "/error").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                // Rutas privadas (requieren autenticación)
                .requestMatchers("/recetas/**").authenticated()

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )

            // Configuración de login
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/recetas", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // Configuración de logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/recetas")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // CSRF habilitado por defecto en Spring Security
            .csrf(csrf -> csrf.csrfTokenRepository(org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse()))

            // Headers de seguridad robustos
            .headers(headers -> headers
                // Previene ataques de tipo MIME sniffing
                .contentTypeOptions(contentTypeOptions -> contentTypeOptions.disable())
                .xssProtection(xss -> xss.disable()) // Moderno, se usa CSP en su lugar

                // Previene clickjacking
                .frameOptions(frameOptions -> frameOptions.deny())

                // Content Security Policy estricta
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; " +
                                    "img-src 'self' data:; " +
                                    "script-src 'self'; " +
                                    "style-src 'self' 'unsafe-inline'; " +
                                    "font-src 'self'; " +
                                    "object-src 'none'; " +
                                    "base-uri 'self'; " +
                                    "form-action 'self'")
                )

                // Referrer Policy
                .referrerPolicy(referrer -> referrer
                    .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)
                )

                // Permissions Policy (antes Feature Policy)
                .addHeaderWriter((request, response) -> {
                    response.setHeader("Permissions-Policy",
                        "geolocation=(), microphone=(), camera=(), payment=(), usb=()");
                })

                // X-Content-Type-Options
                .addHeaderWriter((request, response) -> {
                    response.setHeader("X-Content-Type-Options", "nosniff");
                })
            );

        return http.build();
    }

    /**
     * Configuración de usuarios en memoria con contraseñas BCrypt.
     *
     * Usuarios configurados:
     * 1. admin@demo.cl / P4ssw0rd! (ROLE_ADMIN)
     * 2. chef@demo.cl / P4ssw0rd! (ROLE_USER)
     * 3. invitado@demo.cl / P4ssw0rd! (ROLE_USER)
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        // Usuario administrador
        UserDetails admin = User.builder()
            .username("admin@demo.cl")
            .password(passwordEncoder.encode("P4ssw0rd!"))
            .roles("ADMIN")
            .build();

        // Usuario chef
        UserDetails chef = User.builder()
            .username("chef@demo.cl")
            .password(passwordEncoder.encode("P4ssw0rd!"))
            .roles("USER")
            .build();

        // Usuario invitado
        UserDetails invitado = User.builder()
            .username("invitado@demo.cl")
            .password(passwordEncoder.encode("P4ssw0rd!"))
            .roles("USER")
            .build();

        return new InMemoryUserDetailsManager(admin, chef, invitado);
    }

    /**
     * Bean para encriptación de contraseñas usando BCrypt.
     * BCrypt es un algoritmo robusto y resistente a ataques de fuerza bruta.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
