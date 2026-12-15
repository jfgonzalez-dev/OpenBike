# OpenBike

Aplicación web desarrollada con **Spring Boot**, **Thymeleaf**, **Spring Data JPA / Hibernate** y **MySQL** orientada a la gestión y seguimiento de competiciones ciclistas, etapas, equipos, corredores, clasificaciones, meteorología, recorridos en mapa y administración del sistema.

## Descripción del proyecto y temática elegida

**OpenBike** toma como temática el **ciclismo en ruta y la organización de pruebas/competiciones ciclistas** (vueltas, etapas, puntos de paso/localizaciones, equipos, corredores y clasificaciones).

El objetivo de la aplicación es centralizar en una interfaz web ágil tanto la consulta de datos deportivos y geográficos/meteorológicos de cada etapa como la gestión administrativa de usuarios, estadísticas globales y auditoría de acciones relevantes.

## Lista de funcionalidades implementadas

* **Gestión y consulta de entidades ciclistas:**
  * Listado de **Competiciones**, **Etapas**, **Equipos**, **Corredores**, **Localizaciones** y **Seguimientos**.
  * Visualización de **Clasificaciones** y exportación a **CSV** (clasificación global o filtrada por etapa).
* **Visualización interactiva de recorridos en mapa:**
  * Vista de mapa por etapa (`/etapas/{id}`) que consulta las localizaciones de la etapa y dibuja marcadores y trazado de ruta sobre un mapa interactivo.
* **Consulta meteorológica:**
  * Búsqueda por ciudad (`/tiempo`) con datos meteorológicos actuales y previsión por días.
* **Registro y verificación por correo:**
  * Flujo de registro y verificación de correo electrónico (`/verificacion`).
* **Inicio de sesión OAuth2:** acceso con Google o GitHub; las cuentas se vinculan por correo electrónico y las nuevas cuentas reciben el rol `USER`.
* **Panel de administración (`/admin`):**
  * Indicadores y estadísticas generales del sistema (usuarios, usuarios activos, competiciones, etapas, equipos y corredores).
  * Gestión de usuarios: activar/desactivar cuentas y alternar roles (`ADMIN` / `USER`).
  * **Registro de auditoría** (`audit_log`) con fecha/hora, usuario, acción y detalle.
* **Carga inicial de datos (`DataSeeder` + `seed.sql`):**
  * Sembrado automático en entornos no productivos (`!prod`) cuando la base de datos está vacía, ejecutando el script SQL con datos de prueba (mínimo 20 registros por tabla).

## APIs utilizadas y justificación de su elección

* **OpenWeather API (`/tiempo`):**
  * *Justificación:* Permite consultar condiciones actuales y previsión diaria por ciudad, un dato útil para planificar o seguir etapas ciclistas expuestas a cambios de temperatura, lluvia y viento.
* **Mailgun API (`/verificacion` y notificaciones por correo):**
  * *Justificación:* Facilita el envío transaccional de correos (como códigos/enlaces de verificación de cuenta) mediante una API HTTP dedicada sin depender de configurar un servidor SMTP propio en local.
* **Leaflet.js + teselas de OpenStreetMap (`/etapas/{id}`):**
  * *Justificación:* Librería ligera, de código abierto y sin coste de clave de API para renderizar marcadores de localizaciones y la polilínea del recorrido de cada etapa de forma rápida en el navegador.

## Instrucciones de instalación y configuración

### Requisitos previos
* **Java 17+** (verificado con JDK 17)
* **Maven** (o el wrapper `./mvnw` incluido en el repositorio)
* **MySQL 8.x** en ejecución

### 1. Clonar el repositorio
```bash
git clone <url-del-repositorio>
cd _OpenBike
```

### 2. Crear la base de datos en MySQL
```sql
CREATE DATABASE openbike CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configurar variables de entorno
Crea un archivo `.env` en la raíz del proyecto a partir de `.env.example` antes de arrancar la aplicación:
```bash
# Base de datos
DB_URL=jdbc:mysql://localhost:3306/openbike
DB_USERNAME=root
DB_PASSWORD=tu_password

# Mailgun
MAILGUN_API_KEY=tu_mailgun_api_key
MAILGUN_DOMAIN=tu_dominio_mailgun

# OpenWeather
OPENWEATHER_API_KEY=tu_openweather_api_key

# OAuth2 Google (credenciales OAuth Client ID de tipo aplicación web)
GOOGLE_CLIENT_ID=tu_google_client_id
GOOGLE_CLIENT_SECRET=tu_google_client_secret

# OAuth2 GitHub (OAuth App)
GITHUB_CLIENT_ID=tu_github_client_id
GITHUB_CLIENT_SECRET=tu_github_client_secret

# Lista opcional, separada por comas, de correos autorizados como ADMIN
OAUTH_ADMIN_EMAILS=admin@ejemplo.com
```

Configura en Google y GitHub la URL de callback `http://localhost:8080/login/oauth2/code/google` y `http://localhost:8080/login/oauth2/code/github`, respectivamente. Para producción, registra las URLs HTTPS del dominio desplegado en ambos proveedores. GitHub debe solicitar el alcance `read:user,user:email` para poder recuperar el correo principal verificado cuando el usuario lo mantiene privado.

Los endpoints de inicio son `/oauth2/authorization/google` y `/oauth2/authorization/github`; la pantalla de acceso está en `/login`. Si las credenciales de un proveedor no están configuradas, la aplicación puede arrancar igualmente y no mostrará su botón de acceso. El área `/admin/**` requiere una sesión con rol `ADMIN`. Para conceder ese rol en el primer acceso OAuth, añade el correo a `OAUTH_ADMIN_EMAILS`; las cuentas ya existentes conservan el rol almacenado.

### 4. Ejecutar la aplicación
Con variables de entorno cargadas vía `spring-dotenv`:
```bash
./mvnw spring-boot:run
```

Al iniciar por primera vez sobre una base de datos vacía (con perfil distinto de `prod`), `DataSeeder` ejecutará automáticamente `src/main/resources/sql/seed.sql` para poblar las tablas con datos de prueba. La aplicación quedará disponible en `http://localhost:8080`.

## Credenciales de prueba para cada rol
El script de seed (`src/main/resources/sql/seed.sql`) genera usuarios de prueba con los roles definidos en la aplicación (`ADMIN` y `USER`):

- **Rol `ADMIN`:**
  - **Nombre:** Admin OpenBike
  - **Email:** admin@openbike.local
  - **Estado:** Activo (`1`)
- **Rol `USER`:**
  - **Nombre:** Laura Gómez
  - **Email:** laura.gomez@openbike.local
  - **Estado:** Activo (`1`)

## Capturas de pantalla de todas las vistas principales

### Inicio (/):
![Inicio](docs/screenshots/01-inicio.png)

### Competiciones (/competiciones):
![Competiciones](docs/screenshots/02-competiciones.png)

### Etapas (/etapas):
![Etapas](docs/screenshots/03-etapas.png)

### Mapa de recorrido de etapa (/etapas/{id}):
![Mapa de etapa](docs/screenshots/04-mapa-etapa.png)

### Equipos (/equipos):
![Equipos](docs/screenshots/05-equipos.png)

### Corredores (/corredores):
![Corredores](docs/screenshots/06-corredores.png)

### Clasificaciones y exportación CSV (/clasificaciones):
![Clasificaciones](docs/screenshots/07-clasificaciones.png)

### Localizaciones (/localizaciones):
![Localizaciones](docs/screenshots/08-localizaciones.png)

### Usuarios (/usuarios):
![Usuarios](docs/screenshots/09-usuarios.png)

### Seguimientos (/seguimientos):
![Seguimientos](docs/screenshots/10-seguimientos.png)

### Tiempo / meteorología (/tiempo):
![Tiempo](docs/screenshots/11-tiempo.png)

### Registro y verificación (/verificacion):
![Verificación](docs/screenshots/12-verificacion.png)

### Panel de administración (/admin):
![Panel de administración](docs/screenshots/13-panel-admin.png)

### Inicio de Sesión (/login):
![Inicio de Sesión](docs/screenshots/14-inicio-sesion.png)