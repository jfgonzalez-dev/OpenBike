---
marp: true
theme: uncover
size: 16:9
paginate: true
header: 'OpenBike · DWESE'
footer: 'DWESE · Diciembre 2026'
style: |
  section {
    padding: 70px 65px;
    font-size: 22px;
    line-height: 1.45;
    color: #1e293b;
    text-align: left;
  }
  section.lead {
    background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%);
    color: #f8fafc;
    text-align: center;
  }
  section.lead h1 {
    color: #ffffff;
    font-size: 56px;
    margin-bottom: 12px;
  }
  section.lead h3 {
    color: #93c5fd;
    font-weight: 400;
    margin-top: 0;
  }
  h2 {
    color: #1e3a8a;
    text-align: left;
    border-bottom: 3px solid #3b82f6;
    padding-bottom: 8px;
    margin-bottom: 22px;
  }
  code {
    background: #eff6ff;
    color: #1d4ed8;
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 0.88em;
  }
  table {
    font-size: 19px;
    width: 100%;
    border-collapse: collapse;
  }
  th {
    background-color: #1e3a8a;
    color: white;
  }
  header, footer {
    left: 65px;
    right: 65px;
    text-align: left;
    color: #64748b;
    font-size: 14px;
  }
  header {
    top: 26px;
  }
  footer {
    bottom: 26px;
  }
---

<!-- _class: lead -->
<!-- _paginate: false -->
<!-- _header: "" -->
<!-- _footer: "" -->

# OpenBike
### Web de Seguimiento de Eventos de Bicicleta de Carretera

**Juan Francisco González Gómez** · **Mauricio León Figuereo**
**Javier Millán Rodríguez** · **Alejandro Gutiérrez García**

DWESE · Diciembre 2026

---

## 1. Arquitectura del Sistema

![bg right:55%](./arquitectura.svg)

- **Monolítica en capas (MVC)** con Spring Boot
- **Capa Web:** Controladores MVC con Thymeleaf
- **Capa de Negocio:** Lógica de dominio, cálculos de clasificación y auditoría
- **Capa de Datos:** Spring Data JPA sobre **MySQL**
- **Integraciones externas:** OpenWeather, Mailgun y OpenStreetMap

---

## 2. Flujo de Datos y Componentes

Ciclo estándar de una petición en OpenBike (ej. consulta o registro de datos):

1. **Vista (Thymeleaf + Bootstrap 5):** El usuario interactúa desde plantillas modulares (`fragments/layout.html`).
2. **Controlador:** Recibe la petición HTTP (MVC o `LocalizacionApiController` vía DTOs como `LocalizacionDto` / `Tiempo`).
3. **Servicio:** Ejecuta validaciones, reglas de negocio y registra acciones en `AuditLogService`.
4. **Repositorio (JPA):** Consulta o persiste entidades en **MySQL** (`Competicion`, `Etapa`, `Corredor`, `Clasificacion`, etc.).
5. **Respuesta:** Renderiza la vista HTML actualizada, devuelve JSON (mapas) o genera descarga **CSV**.

---

## 3. Módulos y Funcionalidades

![bg right:48% 88%](./screenshots/13-panel-admin.png)

- **Gestión deportiva:** Competiciones, etapas, equipos, corredores y clasificaciones.
- **Mapas y Localización:** Rutas por etapa (`etapa/mapa.html` + API REST).
- **Meteorología:** Clima por etapa vía `TiempoService` (OpenWeather).
- **Usuarios y Verificación:** Registro, roles (`UsuarioRolEnum`) y confirmación por email.
- **Panel Admin:** Auditoría (`AuditLog`), exportación **CSV** y `seed.sql`.

---

## 4. Tecnologías Usadas

| Capa | Tecnología | Propósito en el proyecto |
| :--- | :--- | :--- |
| **Backend** | **Java + Spring Boot (Web)** | Controladores MVC, API REST y servicios |
| **Frontend** | **Thymeleaf + Bootstrap 5** | Renderizado SSR, *fragments* y UI homogénea |
| **Persistencia** | **Spring Data JPA + MySQL** | Mapeo ORM (10 entidades) y repositorios CRUD |
| **Utilidades** | **Lombok + `spring-dotenv`** | Reducción de *boilerplate* y gestión de `.env` |
| **APIs / Servicios** | **OpenWeather + Mailgun** | Datos meteorológicos y envío de emails de verificación |
| **Build / Testing** | **Maven Wrapper + JUnit** | Compilación reproducible (`mvnw`) y tests de servicio |

---

## 5. Justificación Técnica

### ¿Por qué este stack?

- **Monolito Spring Boot + Thymeleaf:** Ideal para un equipo de 4 personas con plazo ajustado; evita duplicar lógica y gestionar CORS entre un front y back separados.
- **Bootstrap 5 + Fragments:** Permitió unificar 13 vistas rápidamente manteniendo un diseño coherente (`fragments/layout.html`).
- **`spring-dotenv` + `.env.example`:** Simplificó compartir claves de **OpenWeather**, **Mailgun** y **MySQL** sin exponer secretos en `application.properties`.

> *Trade-off asumido:* El acoplamiento SSR (Thymeleaf) agilizó la entrega inicial frente a una SPA, dejando la puerta abierta a exponer más endpoints REST.

---

## 6. Problemas Encontrados

Retos reales detectados durante el desarrollo (reflejados en el historial de Git):

1. **Gestión de secretos y dependencias problemáticas**
   - *Síntoma:* Variables de entorno acopladas en `application.properties`, librería inicial de email defectuosa y dependencia pesada de `Datafaker`.
2. **Testabilidad, *nulls* y entidades sin inicializar**
   - *Síntoma:* Dificultad para testear `TiempoService`, posible `NullPointerException` en `VerificationService` (`codigoIntroducido`) y listas nulas en el modelo.
3. **Integración en equipo y conflictos en vistas**
   - *Síntoma:* Conflictos de *merge* en plantillas (`etapa/list.html`) e inconsistencias visuales antes de estandarizar la UI.

---

## 7. Soluciones Implementadas

| Problema | Solución aplicada | Resultado |
| :--- | :--- | :--- |
| **Secretos y librerías** | `spring-dotenv` + cambio de librería en `EmailService` + purga de `Datafaker` por `seed.sql` | Entorno limpio, seguro y arranque determinista |
| **Bugs y tests** | Inyección por constructor en `TiempoService`, control de `null` e inicialización de listas | `TiempoServiceTest` pasando y modelo robusto |
| **Trabajo en equipo** | Flujo con ramas `feature/*`, *Pull Requests* (6 PRs) y `fragments` con Bootstrap 5 | UI unificada y merges ordenados |

### Lección aprendida
- Inyectar dependencias por constructor y definir datos semilla reproducibles (`seed.sql`) desde el inicio ahorra horas de depuración en equipo.

---

## 8. Posibles Mejoras Futuras

### Corto plazo (Seguridad y Calidad)
- **Spring Security:** Protección real de rutas por `UsuarioRolEnum`, cifrado de contraseñas y control de acceso al panel admin.
- **Testing y CI:** Ampliar cobertura (actualmente `TiempoServiceTest`) y automatizar builds con **GitHub Actions**.

### Medio / Largo plazo (Infraestructura y Producto)
- **Migraciones y Contenedores:** Añadir **Flyway/Liquibase** y **Docker Compose** (App + MySQL) para despliegue en un comando.
- **Tiempo real:** Evolucionar `LocalizacionApiController` con **WebSockets / SSE** para seguimiento en vivo de corredores.

---

<!-- _class: lead -->
<!-- _paginate: false -->

# Conclusiones

- **OpenBike** resuelve el seguimiento integral de competiciones ciclistas con una arquitectura MVC limpia y extensible.
- **Integración real** de múltiples módulos: mapas, meteorología, verificación por email, auditoría y exportación CSV.
- **Trabajo colaborativo** consolidado con Git Flow, PRs y base lista para escalar en seguridad y tiempo real.

### ¡Gracias! ¿Alguna pregunta?