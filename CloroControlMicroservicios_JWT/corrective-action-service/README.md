# CloroControl Corrective Action Service

Servicio Spring Boot independiente de CloroControl.

- Puerto HTTP: `8082`
- Base de datos MariaDB: `clorocontrol_actions`
- XAMPP/MariaDB en el equipo del usuario: `127.0.0.1:3307`
- Java: 17
- Construcción: Maven

## Ejecutar

1. Iniciar MySQL desde XAMPP.
2. Crear la base de datos `clorocontrol_actions` desde phpMyAdmin o ejecutar el script `../sql/01_create_databases.sql`.
3. Ejecutar `mvn clean test`.
4. Ejecutar `mvn spring-boot:run`.
5. Consultar `http://localhost:8082/api/health`.

Si XAMPP usa otro puerto, definir `DB_URL`, por ejemplo:

```text
jdbc:mariadb://127.0.0.1:3306/clorocontrol_actions?sslMode=disable
```

## API

GET /api/health

Este servicio es independiente y administra exclusivamente sus propios datos y esquema MariaDB.


## Seguridad JWT

Este servicio requiere `Authorization: Bearer <token>` en todos los endpoints de negocio. Solo `/api/health` es público. El token lo emite User Service (puerto 8083), firmado con HS512, e incluye `role` y `assignedFarms`. Configurar el mismo `JWT_SECRET` en los tres procesos.

- Token ausente, inválido o expirado: HTTP 401.
- Rol o granja sin permisos: HTTP 403.
- OPERARIO, SUPERVISOR y AUDITOR acceden solo a las granjas incluidas en `assignedFarms`. JEFATURA puede consultar todas las granjas. AUDITOR y JEFATURA son de solo lectura.

El cuerpo de `POST /api/actions` y `PUT /api/actions/{clientId}` requiere el campo `farm`, que se copia desde la medición asociada en la aplicación Android.
