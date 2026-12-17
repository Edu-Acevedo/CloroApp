# CloroControl User Service

Microservicio independiente de usuarios y autenticación para CloroControl. Está separado de Measurement Service y Corrective Action Service: tiene su propio `pom.xml`, aplicación Spring Boot, puerto, esquema MariaDB, entidades, repositorios, servicios, controladores y ciclo de ejecución.

## Tecnología

- Java 17
- Spring Boot 3.5.16
- Spring Web, Spring Data JPA, Spring Validation y Spring Security
- MariaDB Connector/J 3.5.11
- JWT (JJWT 0.12.6)
- BCrypt para almacenar contraseñas con hash
- JUnit 5 y Mockito para pruebas unitarias

## Responsabilidad

- Autenticar usuarios mediante correo y contraseña.
- Emitir tokens JWT Bearer.
- Entregar rol, granjas asignadas y permisos derivados del rol.
- Consultar el perfil de la sesión autenticada.
- Administrar cuentas (crear, consultar, actualizar y eliminar) desde una sesión JEFATURA.

Los roles y permisos respetan `UserSession.kt` de Android:

| Rol | Registrar mediciones | Registrar acciones | Validar acciones |
|---|---:|---:|---:|
| OPERARIO | Sí | Sí | No |
| SUPERVISOR | Sí | Sí | Sí |
| JEFATURA | No | No | No |
| AUDITOR | No | No | No |

JEFATURA puede consultar todas las granjas. AUDITOR solo consulta las granjas incluidas en `assignedFarms`. Las asignaciones de granjas replican las 20 cuentas demo de Android.

## Base de datos XAMPP

Crear en phpMyAdmin:

```sql
CREATE DATABASE IF NOT EXISTS clorocontrol_users
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Configuración por defecto para el equipo donde se preparó el proyecto:

- URL JDBC: `jdbc:mariadb://127.0.0.1:3307/clorocontrol_users?sslMode=disable`
- Usuario: `root`
- Contraseña: vacía (si tu instalación tiene contraseña, define `DB_PASSWORD`).
- Puerto HTTP de este servicio: `8083`.

Spring Data JPA crea/actualiza las tablas `users` y `user_assigned_farms` al iniciar. No se deben crear manualmente.

## Ejecutar

Requisitos: Java 17+ y Maven 3.6.3+.

```bash
mvn clean test
mvn spring-boot:run
```

En Windows también puedes usar `INICIAR_USER_SERVICE.bat`. Para ejecutar las pruebas: `PROBAR_USER_SERVICE.bat`.

Comprobar disponibilidad:

```text
GET http://localhost:8083/api/health
```

## Cuentas demo

El servicio crea 20 cuentas (si no existen), iguales a las de `DemoAccounts` de Android:

| Rol | Correos |
|---|---|
| OPERARIO | `operario@demo.cl`, `operario02@demo.cl`, `operario03@demo.cl`, `operario04@demo.cl`, `operario05@demo.cl` |
| SUPERVISOR | `supervisor@demo.cl`, `supervisor02@demo.cl`, `supervisor03@demo.cl`, `supervisor04@demo.cl`, `supervisor05@demo.cl` |
| JEFATURA | `jefatura@demo.cl`, `jefatura02@demo.cl`, `jefatura03@demo.cl`, `jefatura04@demo.cl`, `jefatura05@demo.cl` |
| AUDITOR | `auditor@demo.cl`, `auditor02@demo.cl`, `auditor03@demo.cl`, `auditor04@demo.cl`, `auditor05@demo.cl` |

Contraseña inicial de todas las cuentas: `Demo123`. El valor se almacena como BCrypt hash, nunca como texto plano. Estas son cuentas académicas ficticias; cambiar las credenciales antes de utilizar datos reales.

## Endpoints

Público:

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/health` | Estado del servicio |
| POST | `/api/auth/login` | Iniciar sesión y obtener JWT |

Requieren `Authorization: Bearer <token>`:

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/auth/me` | Cualquier usuario autenticado |
| GET | `/api/users` | JEFATURA |
| GET | `/api/users/{id}` | JEFATURA |
| POST | `/api/users` | JEFATURA |
| PUT | `/api/users/{id}` | JEFATURA |
| DELETE | `/api/users/{id}` | JEFATURA |

### Ejemplo de login

`POST http://localhost:8083/api/auth/login`

```json
{
  "email": "jefatura@demo.cl",
  "password": "Demo123"
}
```

Respuesta (resumen):

```json
{
  "token": "<JWT>",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "user": {
    "id": 1,
    "email": "jefatura@demo.cl",
    "role": "JEFATURA",
    "assignedFarms": ["Granja Norte", "Granja Central", "Granja Sur"],
    "canRegisterMeasurements": false,
    "canRegisterActions": false,
    "canValidateActions": false,
    "active": true
  }
}
```

Para consultar el perfil, enviar el token como encabezado Bearer a `GET /api/auth/me`. Las solicitudes de administración de usuarios también requieren token de una cuenta JEFATURA.

### Ejemplo crear usuario

`POST /api/users` (autenticado como JEFATURA):

```json
{
  "email": "operario06@demo.cl",
  "password": "Clave123",
  "role": "OPERARIO",
  "assignedFarms": ["Granja Norte"]
}
```

`PUT /api/users/{id}` reemplaza correo, rol y granjas; `password` es opcional y si viene no vacío se actualiza. `active` permite activar/desactivar la cuenta. `DELETE` elimina el usuario del microservicio.

## JWT y seguridad

- Los endpoints de autenticación de login y health son públicos.
- El resto de las rutas exige JWT firmado.
- El filtro valida firma, expiración y vigencia de la cuenta en base de datos.
- La administración de cuentas exige rol `JEFATURA`.
- Contraseñas con BCrypt.
- `JWT_SECRET` permite reemplazar el secreto local. Para HS512 debe ser un secreto privado de al menos 64 bytes. El token incluye `role` y `assignedFarms` para que los otros dos microservicios puedan autorizar cada solicitud sin consultar esta base de datos. El secreto incluido es solo para desarrollo local y debe mantenerse igual en los tres servicios.
- Logout en una app móvil stateless: el cliente debe borrar el token de DataStore. El JWT deja de servir cuando expira; no hay lista de revocación en esta versión académica.

## Integración Android

Base URL emulador Android: `http://10.0.2.2:8083/api/`.

Teléfono físico: `http://IP_LAN_DEL_PC:8083/api/`, con ambos dispositivos en la misma red y puerto permitido en Firewall. No usar `localhost` del teléfono para apuntar al PC.

El Android actualmente guarda email y rol en DataStore. En la integración Retrofit deberá guardar además el JWT y utilizar la respuesta `user` para construir la sesión, manteniendo las comprobaciones de granja y permisos de la app.

## Alcance

Configurado para desarrollo/defensa en red local. No exponerlo a Internet ni utilizar estas cuentas demo en producción. El servicio de usuarios no accede a las tablas de mediciones ni acciones: cada microservicio mantiene su propia base de datos.
