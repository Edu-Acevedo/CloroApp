# CloroControl — Arquitectura de Microservicios Spring Boot

El backend se compone de **tres aplicaciones Spring Boot independientes**, no de un monolito dividido en paquetes. Cada una tiene su propio `pom.xml`, clase principal, puerto, entidades, controladores, servicios, repositorios y esquema de base de datos. Se pueden iniciar, detener, probar y desplegar por separado.

## Arquitectura

```text
CloroControl Android (Kotlin / Compose / MVVM)
   |-- Retrofit --> User & Authentication Service (8083)
   |                  `-- MariaDB: clorocontrol_users
   |-- Retrofit --> Measurement Service (8081)
   |                  `-- MariaDB: clorocontrol_measurements
   `-- Retrofit --> Corrective Action Service (8082)
                      `-- MariaDB: clorocontrol_actions

XAMPP / MariaDB (3307 en el PC de desarrollo)
```

Los tres esquemas son independientes. Las acciones correctivas conservan `measurementClientId` como referencia lógica a una medición, sin crear una clave foránea entre bases de datos. El User Service administra credenciales, roles y asignaciones de granjas.

## Microservicios

| Proyecto | Responsabilidad | Puerto | Base de datos |
|---|---|---:|---|
| `measurement-service` | CRUD de mediciones de cloro | 8081 | `clorocontrol_measurements` |
| `corrective-action-service` | CRUD y validación de acciones correctivas | 8082 | `clorocontrol_actions` |
| `user-service` | Autenticación JWT, roles, usuarios y granjas asignadas | 8083 | `clorocontrol_users` |

## Requisitos

- Java 17 o superior.
- Maven 3.6.3 o superior.
- XAMPP con MariaDB activo.
- En el PC donde se preparó el proyecto, MariaDB escucha en `127.0.0.1:3307`. Comprobar el puerto en los equipos del laboratorio.

## Preparar XAMPP

1. Iniciar MySQL desde XAMPP.
2. Abrir `http://localhost/phpmyadmin`.
3. Ejecutar `sql/01_create_databases.sql` desde la pestaña SQL.
4. Los valores por defecto son usuario `root`, contraseña vacía y puerto `3307`. Si tu instalación difiere, definir `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` para el servicio correspondiente.
5. Spring Data JPA crea/actualiza las tablas al iniciar cada microservicio. No crear las tablas manualmente.

## Iniciar los tres microservicios

En Windows, desde la carpeta raíz ejecutar `INICIAR_TRES.bat`. Se abrirán tres consolas independientes. También se pueden abrir por separado:

```bash
cd measurement-service && mvn spring-boot:run
cd corrective-action-service && mvn spring-boot:run
cd user-service && mvn spring-boot:run
```

Comprobar los tres health checks:

- `http://localhost:8081/api/health`
- `http://localhost:8082/api/health`
- `http://localhost:8083/api/health`

Para ejecutar las pruebas unitarias de los tres, usar `PROBAR_TRES.bat` o correr `mvn clean test` dentro de cada proyecto.

## Endpoints principales

### Measurement Service — 8081

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/health` | Estado |
| GET | `/api/measurements` | Listar |
| GET | `/api/measurements/{clientId}` | Consultar |
| POST | `/api/measurements` | Crear (idempotente por `clientId`) |
| PUT | `/api/measurements/{clientId}` | Actualizar |
| DELETE | `/api/measurements/{clientId}` | Eliminar |

### Corrective Action Service — 8082

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/health` | Estado |
| GET | `/api/actions` | Listar |
| GET | `/api/actions/{clientId}` | Consultar |
| POST | `/api/actions` | Crear (idempotente por `clientId`) |
| PUT | `/api/actions/{clientId}` | Actualizar/validar |
| DELETE | `/api/actions/{clientId}` | Eliminar |

### User & Authentication Service — 8083

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/health` | Público |
| POST | `/api/auth/login` | Público |
| GET | `/api/auth/me` | JWT válido |
| GET | `/api/users` | JWT JEFATURA |
| GET | `/api/users/{id}` | JWT JEFATURA |
| POST | `/api/users` | JWT JEFATURA |
| PUT | `/api/users/{id}` | JWT JEFATURA |
| DELETE | `/api/users/{id}` | JWT JEFATURA |

El JWT del User Service se firma con HS512 y contiene el correo (`sub`), el rol (`role`) y las granjas (`assignedFarms`). Los tres servicios validan la misma firma y expiración mediante `JWT_SECRET`. El secreto predeterminado es solo para desarrollo local; si se cambia, definir el mismo valor en los tres procesos. Los endpoints de negocio en 8081 y 8082 requieren `Authorization: Bearer <token>`; `/api/health` es público.

### Reglas de autorización implementadas

- OPERARIO y SUPERVISOR pueden registrar mediciones y acciones únicamente en granjas asignadas. JEFATURA consulta todas las granjas y AUDITOR consulta solo sus granjas asignadas; ambos son de solo lectura.
- Un OPERARIO puede modificar/eliminar sus propias mediciones y acciones pendientes. Un SUPERVISOR puede modificar/eliminar mediciones de sus granjas y validar/eliminar acciones pendientes de sus granjas.
- AUDITOR puede consultar mediciones y acciones únicamente en las granjas de su claim `assignedFarms`; no puede registrar, modificar, validar ni eliminar. JEFATURA puede consultar todas las granjas, sin operaciones de escritura.
- `CorrectiveActionRequest` incorpora `farm` para que el servicio de acciones pueda comprobar la asignación de granja. Android debe enviar el campo `farm` de la alerta/medición asociada.
- Sin token/token inválido se responde HTTP 401; sin permisos o fuera de las granjas asignadas, HTTP 403.

Después de esta actualización, iniciar sesión nuevamente: los tokens emitidos antes no contienen `assignedFarms` y no sirven para los servicios operacionales protegidos.

## Cuentas demo

El User Service crea las mismas 20 cuentas de `DemoAccounts` en `UserSession.kt`, si aún no existen:

- OPERARIO: `operario@demo.cl`, `operario02@demo.cl` a `operario05@demo.cl`.
- SUPERVISOR: `supervisor@demo.cl`, `supervisor02@demo.cl` a `supervisor05@demo.cl`.
- JEFATURA: `jefatura@demo.cl`, `jefatura02@demo.cl` a `jefatura05@demo.cl`.
- AUDITOR: `auditor@demo.cl`, `auditor02@demo.cl` a `auditor05@demo.cl`.

Contraseña inicial para las cuentas demo: `Demo123`. Se guarda usando BCrypt. Las granjas asignadas se replican desde Android (`Granja Norte`, `Granja Central`, `Granja Sur`). Son credenciales ficticias.

Prueba de login: `POST http://localhost:8083/api/auth/login` con JSON `{"email":"jefatura@demo.cl","password":"Demo123"}`. Usar `Authorization: Bearer <token>` para `/api/auth/me` y la administración de usuarios. Importar `postman/User-Service.postman_collection.json` para una secuencia de pruebas.

## Integración Android

- Emulador Android: `http://10.0.2.2:8081/api/`, `http://10.0.2.2:8082/api/` y `http://10.0.2.2:8083/api/`.
- Teléfono físico: `http://IP_LAN_DEL_PC:8081/api/`, etc., con ambos equipos en la misma red y puertos permitidos por Firewall.
- No usar `localhost` desde el teléfono para referirse al PC.
- Room permanece como persistencia local y WorkManager mantiene la cola offline. Retrofit se integrará después de verificar cada servicio.

El User Service devuelve permisos consistentes con `UserSession.kt`: OPERARIO puede registrar mediciones/acciones; SUPERVISOR además puede validar acciones; JEFATURA puede consultar las tres granjas y AUDITOR consulta solo sus granjas asignadas. Ambos son de solo lectura.

## Rutas de apoyo

- `docs/CONTRATO_ANDROID.md`: nombres y estructuras JSON esperadas por la app.
- `docs/INTEGRACION_ROL_AUDITOR.md`: cambios backend y pruebas de integración del rol AUDITOR.
- `postman/`: colecciones de prueba para los tres servicios.
- `sql/01_create_databases.sql`: creación de los tres esquemas MariaDB.
