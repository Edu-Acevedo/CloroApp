# Integración del rol AUDITOR con Android

Esta revisión alinea los tres microservicios con `UserRole.AUDITOR` y `RolePolicy.AuditorPolicy` de la app Android revisada.

## Comportamiento

- `user-service` acepta AUDITOR como rol persistido, lo incluye en el JWT y devuelve `canRegisterMeasurements=false`, `canRegisterActions=false` y `canValidateActions=false`.
- Las cinco cuentas demo `auditor@demo.cl` y `auditor02@demo.cl` a `auditor05@demo.cl` se crean con contraseña inicial `Demo123`, si no existen. Las asignaciones de granjas coinciden con `DemoAccounts` en Android.
- Measurement Service y Corrective Action Service aceptan la claim `role=AUDITOR`, pero limitan la consulta a las granjas de `assignedFarms`.
- AUDITOR no puede crear, actualizar, validar ni eliminar mediciones o acciones. Estas restricciones se aplican en los servicios backend, aunque una petición se envíe sin pasar por la interfaz Android.
- JEFATURA mantiene la consulta global y sus permisos de solo lectura. OPERARIO y SUPERVISOR mantienen sus reglas previas. La administración `/api/users` continúa reservada a JEFATURA.

## Aplicación de cambios

1. Detener los tres microservicios.
2. Reemplazar el código de backend por esta versión, conservando los archivos de configuración locales y las variables de entorno existentes.
3. Iniciar primero User Service y luego los servicios de mediciones y acciones (o ejecutar `INICIAR_TRES.bat`).
4. Cerrar sesión Android y volver a iniciar para obtener un JWT con el rol y las granjas actualizadas.
5. Probar con `auditor@demo.cl` / `Demo123`: debe poder consultar datos y recibir HTTP 403 al intentar operaciones de escritura.

## Compatibilidad y límites

No se cambiaron rutas HTTP, puertos, nombres de campos JSON, contratos de mediciones/acciones, nombres de base de datos ni dependencias Maven. `spring.jpa.hibernate.ddl-auto=update` mantiene las tablas actuales; la columna de rol ya está definida como texto (`EnumType.STRING`), por lo que AUDITOR no requiere una tabla nueva.

Las pruebas unitarias nuevas y existentes están incluidas, pero deben ejecutarse en un equipo con Maven y las dependencias descargadas mediante `mvn clean test` en cada microservicio.
