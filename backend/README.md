# Infinite Force Gym - Backend (Spring Boot 3 + Java 21)

API REST stateless para el sistema de gestión **Infinite Force Gym**, conectada a la base de datos MySQL `gimnasio_db` mediante JPA/Hibernate (`ddl-auto=validate`) y asegurada con Spring Security + JWT.

---

## Requisitos Previos

- **Java 21 (JDK 21)**
- **MySQL 8.0 / MariaDB** (con la base de datos `gimnasio_db` ya existente)
- **Visual Studio Code** con el paquete de extensiones *Extension Pack for Java* (opcional, también puedes ejecutar todo por terminal usando el Maven Wrapper `./mvnw.cmd`)

---

## Configuración de Entorno (`.env`)

1. Copia `.env.example` a `.env` dentro de `backend/`:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Completa tus valores locales en `.env`:
   ```properties
   SERVER_PORT=8080
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=gimnasio_db
   DB_USER=root
   DB_PASSWORD=
   JWT_SECRET=cambia_esto_por_una_clave_secreta_larga_de_al_menos_32_caracteres
   JWT_EXPIRATION_MS=86400000
   ```
   *(Si usas XAMPP con usuario `root` sin clave, deja `DB_PASSWORD=` vacío).*

---

## Ejecución desde Terminal o Visual Studio Code

### En Terminal (PowerShell / CMD en `backend/`)
```powershell
# Compilar y ejecutar suite de pruebas (JUnit 5 + MockMvc con H2 aislado)
.\mvnw.cmd test

# Arrancar el servidor conectado a MySQL (gimnasio_db)
.\mvnw.cmd spring-boot:run
```

### En Visual Studio Code
1. Abre la carpeta `D:\andry\cursos\Integrador\InfiniForceFinal\backend` (o la raíz `InfiniForceFinal`).
2. Abre `GymBackendApplication.java` y haz clic en **Run** / **Debug** sobre el método `main`.
3. La API estará disponible en: `http://localhost:8080`.

---

## Endpoints de Fase 1

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/health` | Público | Verifica estado del servicio y conexión a MySQL |
| `POST` | `/api/auth/login` | Público *(máx. 5 intentos / 15 min)* | Autentica y retorna JWT (`Bearer`) |
| `GET` | `/api/auth/me` | Autenticado | Devuelve datos del usuario del token |
| `GET` | `/api/socio/status` | `SOCIO` o `ENTRENADOR` | Verificación RBAC de módulo Socio |
| `GET` | `/api/admin/status` | `ADMIN` | Verificación RBAC de módulo Admin |
