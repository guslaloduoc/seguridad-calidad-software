# Sumativa ISY2202 - Aplicación de Recetas con Spring Boot

**Proyecto de Seguridad y Calidad en Desarrollo de Software**

Aplicación web de recetas desarrollada con Spring Boot, Spring Security, Thymeleaf, PostgreSQL y Flyway, cumpliendo con los estándares de seguridad OWASP Top 10.

---

## Características Principales

- Frontend SSR con Thymeleaf
- Spring Security con autenticación y autorización
- Rutas públicas y privadas claramente definidas
- PostgreSQL + Flyway para migraciones versionadas
- Headers de seguridad robustos (CSP, X-Frame-Options, etc.)
- CSRF habilitado en todos los formularios
- Diseño responsive con CSS moderno
- 3 usuarios de prueba con roles diferentes
- Testing con MockMvc

---

## Requisitos Previos

- **Java 17** o superior
- **Maven 3.6+**
- **Docker y Docker Compose** (para BD local)
- **Git**
- **OWASP ZAP** (opcional, para análisis de seguridad)

---

## Estructura del Proyecto

```
sumativa/
├── pom.xml
├── docker-compose.yml
├── .env
├── README.md
├── SECURITY.md
├── INFORME_OWASP.md
├── zap-evidence/
├── src/
│   ├── main/
│   │   ├── java/com/duoc/seguridad_calidad/
│   │   │   ├── SeguridadCalidadApplication.java
│   │   │   ├── config/SecurityConfig.java
│   │   │   ├── controller/HomeController.java
│   │   │   ├── model/Receta.java
│   │   │   ├── repository/RecetaRepository.java
│   │   │   └── service/RecetaService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties
│   │       ├── db/migration/
│   │       │   ├── V1__init_schema.sql
│   │       │   └── V2__seed_recetas.sql
│   │       ├── templates/
│   │       │   ├── layout.html
│   │       │   ├── fragments/
│   │       │   ├── recetas.html
│   │       │   ├── buscar.html
│   │       │   ├── detalle.html
│   │       │   └── login.html
│   │       └── static/
│   │           ├── css/styles.css
│   │           └── images/
│   └── test/java/com/duoc/seguridad_calidad/
│       └── SecurityAndRoutesTests.java
```

---

## Instalación y Ejecución

### 1. Clonar el Repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd sumativa
```

### 2. Iniciar PostgreSQL con Docker

```bash
docker-compose up -d
```

Esto levantará PostgreSQL en el puerto 5432 con las credenciales definidas en `.env`.

### 3. Compilar el Proyecto

```bash
mvn clean install
```

### 4. Ejecutar en Modo Desarrollo

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

O con Maven Wrapper:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

La aplicación estará disponible en: **http://localhost:8080/recetas**

### 5. Ejecutar Tests

```bash
mvn test
```

---

## Usuarios de Prueba

La aplicación tiene 3 usuarios configurados en memoria:

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `admin@demo.cl` | `P4ssw0rd!` | ROLE_ADMIN |
| `chef@demo.cl` | `P4ssw0rd!` | ROLE_USER |
| `invitado@demo.cl` | `P4ssw0rd!` | ROLE_USER |

---

## Rutas de la Aplicación

### Rutas Públicas (sin autenticación)

- `GET /` → Redirige a `/recetas`
- `GET /recetas` → Home con recetas recientes y populares
- `GET /buscar` → Búsqueda de recetas con filtros
- `GET /login` → Formulario de inicio de sesión
- `GET /css/**`, `/js/**`, `/images/**` → Recursos estáticos

### Rutas Privadas (requieren autenticación)

- `GET /recetas/{id}` → Detalle completo de una receta

---

## Funcionalidades Implementadas

### 1. Home (Recetas)
- Muestra recetas recientes (últimos 30 días)
- Muestra recetas populares
- Banners informativos
- Estadísticas (total de recetas, populares)
- Botón de login para usuarios no autenticados

### 2. Búsqueda
- Filtros por: nombre, tipo, ingredientes, país, dificultad
- Resultados dinámicos
- Sin autenticación requerida

### 3. Detalle de Receta (Privada)
- Información completa: ingredientes, instrucciones, tiempo, dificultad
- Breadcrumb de navegación
- Consejos según dificultad
- Solo accesible para usuarios autenticados

---

## Seguridad Implementada

### Headers de Seguridad

- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Referrer-Policy: same-origin`
- `Permissions-Policy: geolocation=(), microphone=(), camera=()`
- `Content-Security-Policy`: Política estricta (default-src 'self', etc.)

### CSRF

- Habilitado en todos los formularios
- Tokens incluidos automáticamente por Thymeleaf

### Contraseñas

- Encriptadas con **BCrypt**
- Usuarios en memoria para simplificar el despliegue

### Validación de Entradas

- Sanitización en búsquedas
- Validación de IDs en rutas
- Manejo de errores 404

---

## Base de Datos

### Flyway Migrations

Las migraciones se ejecutan automáticamente al arrancar la aplicación:

- **V1__init_schema.sql**: Crea la tabla `receta` y el tipo ENUM `dificultad`
- **V2__seed_recetas.sql**: Inserta 10 recetas de ejemplo

### Configuración de Perfiles

#### Desarrollo (`dev`)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sumativa
spring.datasource.username=sumativa
spring.datasource.password=sumativa
```

#### Producción (`prod`)

Variables de entorno requeridas:
- `DB_URL`
- `DB_USER`
- `DB_PASS`
- `PORT` (opcional, default 8080)

---

## Análisis de Seguridad con OWASP ZAP

### Instalación de ZAP

```bash
docker pull owasp/zap2docker-stable
```

### Ejecutar ZAP Baseline Scan

**Escanear /recetas:**

```bash
docker run --rm -t -u zap -v "%cd%:/zap/wrk" owasp/zap2docker-stable zap-baseline.py -t http://host.docker.internal:8080/recetas -r zap_recetas.html
```

**Escanear /buscar:**

```bash
docker run --rm -t -u zap -v "%cd%:/zap/wrk" owasp/zap2docker-stable zap-baseline.py -t http://host.docker.internal:8080/buscar -r zap_buscar.html
```

Los reportes se guardarán en el directorio `zap-evidence/`.

**Nota para Windows:** Reemplaza `$PWD` por `%cd%`

---

## Despliegue en Producción

### 1. Compilar el JAR

```bash
mvn clean package -DskipTests
```

El JAR se generará en `target/seguridad-calidad-0.0.1-SNAPSHOT.jar`.

### 2. Configurar Variables de Entorno

```bash
export DB_URL=jdbc:postgresql://<HOST>:<PORT>/<DATABASE>
export DB_USER=<usuario>
export DB_PASS=<contraseña>
export PORT=8080
```

### 3. Ejecutar en Producción

```bash
java -jar target/seguridad-calidad-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 4. Verificar

Acceder a: `http://[IP]:8080/recetas`

---

## Testing

### Ejecutar todas las pruebas

```bash
mvn test
```

### Pruebas Implementadas

- ✅ Rutas públicas accesibles sin autenticación
- ✅ Rutas privadas protegidas con redirección a login
- ✅ Login con credenciales válidas e inválidas
- ✅ Headers de seguridad presentes
- ✅ Búsqueda con parámetros
- ✅ Acceso con diferentes roles

Ver `SecurityAndRoutesTests.java` para más detalles.

---

## Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Spring Boot | 3.5.7 | Framework principal |
| Spring Security | 6.x | Autenticación y autorización |
| Spring Data JPA | 3.5.7 | Persistencia de datos |
| Thymeleaf | 3.5.7 | Motor de plantillas |
| PostgreSQL | 16 | Base de datos |
| Flyway | Latest | Migraciones de BD |
| Maven | 3.6+ | Gestión de dependencias |
| Java | 17 | Lenguaje de programación |

---

## Cumplimiento OWASP Top 10

Ver [INFORME_OWASP.md](./INFORME_OWASP.md) y [SECURITY.md](./SECURITY.md) para detalles completos sobre las vulnerabilidades analizadas y las correcciones aplicadas.

---

## Autor

**Sumativa ISY2202 S3**
Seguridad y Calidad en Desarrollo de Software
DuocUC

---

## Licencia

Este proyecto es parte de una evaluación académica.
