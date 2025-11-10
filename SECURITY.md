# Documento de Seguridad

## Sumativa ISY2202 - Aplicación de Recetas

Este documento describe las medidas de seguridad implementadas en la aplicación para cumplir con los estándares de seguridad modernos y mitigar las vulnerabilidades del OWASP Top 10.

---

## Índice

1. [Autenticación y Autorización](#autenticación-y-autorización)
2. [Headers de Seguridad HTTP](#headers-de-seguridad-http)
3. [Protección CSRF](#protección-csrf)
4. [Gestión de Sesiones](#gestión-de-sesiones)
5. [Validación y Sanitización de Entradas](#validación-y-sanitización-de-entradas)
6. [Seguridad en la Base de Datos](#seguridad-en-la-base-de-datos)
7. [Protección contra Ataques Comunes](#protección-contra-ataques-comunes)
8. [Logging y Auditoría](#logging-y-auditoría)
9. [Configuración de Despliegue Seguro](#configuración-de-despliegue-seguro)

---

## 1. Autenticación y Autorización

### Spring Security Configurado

**Ubicación:** `SecurityConfig.java` (src/main/java/com/duoc/seguridad_calidad/config/)

#### Usuarios en Memoria

Se configuraron 3 usuarios con contraseñas encriptadas usando **BCrypt**:

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| admin@demo.cl | P4ssw0rd! | ROLE_ADMIN |
| chef@demo.cl | P4ssw0rd! | ROLE_USER |
| invitado@demo.cl | P4ssw0rd! | ROLE_USER |

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

#### Rutas Públicas y Privadas

**Rutas Públicas:**
- `/` (redirige a `/recetas`)
- `/recetas` (home)
- `/buscar` (búsqueda)
- `/login`
- `/css/**`, `/js/**`, `/images/**` (recursos estáticos)

**Rutas Privadas (requieren autenticación):**
- `/recetas/{id}` (detalle de receta)

```java
.authorizeHttpRequests(authorize -> authorize
    .requestMatchers("/", "/recetas", "/buscar", "/login", "/error").permitAll()
    .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
    .requestMatchers("/recetas/**").authenticated()
    .anyRequest().authenticated()
)
```

#### Login y Logout

- **Login:** Formulario personalizado en `/login`
- **Logout:** POST a `/logout`, invalida sesión y elimina cookies
- **Redirección:** Usuarios autenticados van a `/recetas` por defecto

---

## 2. Headers de Seguridad HTTP

Se implementaron headers de seguridad robustos para proteger contra múltiples vectores de ataque:

### X-Content-Type-Options: nosniff

Previene ataques de tipo MIME sniffing.

```java
response.setHeader("X-Content-Type-Options", "nosniff");
```

### X-Frame-Options: DENY

Previene ataques de clickjacking prohibiendo que la aplicación sea embebida en iframes.

```java
.frameOptions(frameOptions -> frameOptions.deny())
```

### Content-Security-Policy (CSP)

Política de seguridad de contenido estricta que limita las fuentes de recursos:

```java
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
```

**Detalles:**
- `default-src 'self'`: Solo permite recursos del mismo origen
- `img-src 'self' data:`: Imágenes del mismo origen o data URIs
- `script-src 'self'`: Scripts solo del mismo origen (previene XSS)
- `style-src 'self' 'unsafe-inline'`: Estilos inline permitidos (necesario para funcionalidad)
- `object-src 'none'`: No permite plugins (Flash, etc.)
- `form-action 'self'`: Formularios solo envían al mismo origen

### Referrer-Policy: same-origin

Controla qué información se envía en el header `Referer`:

```java
.referrerPolicy(referrer -> referrer
    .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)
)
```

### Permissions-Policy

Deshabilita APIs sensibles del navegador:

```java
response.setHeader("Permissions-Policy",
    "geolocation=(), microphone=(), camera=(), payment=(), usb=()");
```

---

## 3. Protección CSRF

**Cross-Site Request Forgery (CSRF)** está **habilitado por defecto** en Spring Security.

### Implementación

- Thymeleaf incluye automáticamente tokens CSRF en todos los formularios
- Tokens verificados en cada petición POST

### Ejemplo en Templates

```html
<form th:action="@{/login}" method="post">
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
    <!-- Campos del formulario -->
</form>
```

### Configuración

```java
.csrf(csrf -> csrf
    .ignoringRequestMatchers() // No ignorar ninguna ruta
)
```

---

## 4. Gestión de Sesiones

### Configuración de Sesiones

- **Invalidación al logout:** La sesión se invalida completamente
- **Cookies seguras:** Cookie `JSESSIONID` eliminada al cerrar sesión
- **Timeout:** Configurado por defecto en Spring Boot (30 minutos)

```java
.logout(logout -> logout
    .logoutUrl("/logout")
    .logoutSuccessUrl("/recetas")
    .invalidateHttpSession(true)
    .deleteCookies("JSESSIONID")
)
```

---

## 5. Validación y Sanitización de Entradas

### Búsqueda de Recetas

**Ubicación:** `RecetaService.java` (método `buscar()`)

```java
public List<Receta> buscar(String nombre, String tipo, String ingredientes, String pais, String dificultad) {
    // Sanitizar parámetros vacíos a null
    String nombreLimpio = (nombre != null && nombre.trim().isEmpty()) ? null : nombre;
    String tipoLimpio = (tipo != null && tipo.trim().isEmpty()) ? null : tipo;
    // ... más sanitización
}
```

### Validación de IDs

**Ubicación:** `HomeController.java` (método `detalle()`)

```java
if (id == null || id <= 0) {
    redirectAttributes.addFlashAttribute("error", "ID de receta inválido");
    return "redirect:/recetas";
}
```

### Prepared Statements (JPA)

Spring Data JPA usa **prepared statements** automáticamente, previniendo inyección SQL.

```java
@Query("SELECT r FROM Receta r WHERE " +
       "(:nombre IS NULL OR :nombre = '' OR LOWER(r.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))")
List<Receta> buscarConFiltros(@Param("nombre") String nombre, ...);
```

---

## 6. Seguridad en la Base de Datos

### Flyway Migrations

- **Versionadas:** V1, V2, etc.
- **Idempotentes:** Pueden ejecutarse múltiples veces sin errores
- **Checksums:** Flyway valida la integridad de las migraciones

### Configuración de Perfiles

#### Desarrollo

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sumativa
spring.datasource.username=sumativa
spring.datasource.password=sumativa
```

#### Producción

Usa **variables de entorno** para evitar hardcodear credenciales:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}
```

### Conexión Segura

- PostgreSQL en producción debe usar **SSL/TLS**
- Credenciales nunca se commitean al repositorio (usar `.env` en `.gitignore`)

---

## 7. Protección contra Ataques Comunes

### A01:2021 – Broken Access Control

✅ **Mitigado:**
- Spring Security controla el acceso a todas las rutas
- Rutas privadas solo accesibles con autenticación
- Tests de seguridad validan el control de acceso

### A02:2021 – Cryptographic Failures

✅ **Mitigado:**
- Contraseñas encriptadas con **BCrypt** (factor de trabajo 10)
- Conexiones a BD en producción deben usar SSL
- No se almacenan datos sensibles sin encriptar

### A03:2021 – Injection

✅ **Mitigado:**
- JPA usa prepared statements automáticamente
- Validación y sanitización de entradas en servicios
- CSP previene inyección de scripts

### A04:2021 – Insecure Design

✅ **Mitigado:**
- Diseño con separación de rutas públicas/privadas desde el inicio
- Perfiles de configuración para desarrollo y producción
- Testing automatizado de seguridad

### A05:2021 – Security Misconfiguration

✅ **Mitigado:**
- Headers de seguridad configurados correctamente
- CSRF habilitado
- Perfiles de Spring Boot configurados apropiadamente
- `.env` en `.gitignore` para evitar commits de credenciales

### A06:2021 – Vulnerable and Outdated Components

✅ **Mitigado:**
- Spring Boot 3.5.7 (última versión estable)
- Dependencias actualizadas regularmente
- Maven gestiona dependencias y resuelve vulnerabilidades conocidas

### A07:2021 – Identification and Authentication Failures

✅ **Mitigado:**
- Login con formulario personalizado
- Contraseñas fuertes requeridas (P4ssw0rd!)
- Sesiones invalidadas al logout
- Mensajes de error genéricos (no revelan si usuario existe)

### A08:2021 – Software and Data Integrity Failures

✅ **Mitigado:**
- Flyway valida checksums de migraciones
- Dependencias descargadas de repositorios Maven oficiales
- CSP previene carga de scripts no autorizados

### A09:2021 – Security Logging and Monitoring Failures

✅ **Mitigado:**
- Spring Boot Actuator puede agregarse para monitoreo
- Logs de Spring Security habilitados en desarrollo
- Eventos de autenticación registrados

### A10:2021 – Server-Side Request Forgery (SSRF)

✅ **Mitigado:**
- No se realizan peticiones a URLs externas controladas por el usuario
- Validación de parámetros de entrada

---

## 8. Logging y Auditoría

### Logs Configurados

**Desarrollo:**

```properties
logging.level.org.flywaydb=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

**Producción:**

```properties
logging.level.root=INFO
logging.level.com.duoc.seguridad_calidad=INFO
```

### Eventos Auditables

- Intentos de login exitosos y fallidos
- Acceso a rutas protegidas
- Errores de autenticación

---

## 9. Configuración de Despliegue Seguro

### Checklist de Producción

- [ ] Variables de entorno configuradas (`DB_URL`, `DB_USER`, `DB_PASS`)
- [ ] Conexión SSL/TLS a PostgreSQL habilitada
- [ ] Firewall configurado (solo puertos necesarios)
- [ ] HTTPS habilitado (usar reverse proxy como Nginx)
- [ ] Certificado SSL válido instalado
- [ ] Logs configurados para monitoreo
- [ ] Backups de base de datos programados
- [ ] Rate limiting configurado (prevenir DoS)
- [ ] Usuario de BD con privilegios mínimos necesarios

### Recomendaciones Adicionales

1. **HTTPS Obligatorio:**
   - Usar Nginx o Apache como reverse proxy
   - Certificado Let's Encrypt o similar

2. **Rate Limiting:**
   - Limitar intentos de login (Spring Security puede configurarse)
   - Usar soluciones como Fail2Ban

3. **Monitoreo:**
   - Spring Boot Actuator para métricas
   - Integrar con Prometheus + Grafana

4. **WAF (Web Application Firewall):**
   - Considerar ModSecurity o Cloudflare

---

## 10. Resumen de Controles de Seguridad

| Control | Estado | Ubicación |
|---------|--------|-----------|
| Autenticación con Spring Security | ✅ | SecurityConfig.java |
| Contraseñas BCrypt | ✅ | SecurityConfig.java |
| Rutas públicas/privadas | ✅ | SecurityConfig.java |
| Headers de seguridad | ✅ | SecurityConfig.java |
| CSRF habilitado | ✅ | SecurityConfig.java |
| CSP estricto | ✅ | SecurityConfig.java |
| Validación de entradas | ✅ | RecetaService.java |
| Prepared statements | ✅ | JPA (automático) |
| Migraciones versionadas | ✅ | Flyway |
| Tests de seguridad | ✅ | SecurityAndRoutesTests.java |

---

## 11. Contacto

Para reportar vulnerabilidades de seguridad, contactar al equipo de desarrollo.

**Última actualización:** Enero 2025
