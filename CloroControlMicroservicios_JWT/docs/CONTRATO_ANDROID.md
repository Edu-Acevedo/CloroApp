# Contrato de integración Android

Este contrato conserva los nombres exactos que actualmente construye `ChlorineRepository`.

## Measurement Service — base URL `/api/`

`POST measurements` JSON:

```json
{
  "clientId": "UUID-del-cliente",
  "farm": "Granja Norte",
  "shed": "Galpón 1",
  "pointCode": "P1",
  "location": "Entrada",
  "chlorinePpm": 3.5,
  "measuredAt": 1764700000000,
  "status": "NORMAL",
  "createdBy": "operario@clorocontrol.cl"
}
```

GET `/measurements` retorna un arreglo JSON que contiene esos campos más `id`, `receivedAt` y `updatedAt`.

## Corrective Action Service — base URL `/api/`

`POST actions` JSON:

```json
{
  "clientId": "UUID-accion",
  "measurementClientId": "UUID-medicion-original",
  "farm": "Granja Norte",
  "verificationMeasurementClientId": "UUID-medicion-verificacion",
  "description": "Ajuste de dosificación de cloro",
  "responsible": "operario@clorocontrol.cl",
  "createdAt": 1764700000000,
  "verifiedPpm": 3.5,
  "evidenceSource": "Cámara",
  "evidenceAvailable": true,
  "status": "PENDIENTE_VALIDACION",
  "validatedBy": null
}
```

GET `/actions` retorna un arreglo JSON con los nombres requeridos por `MeasurementSyncWorker`, incluyendo `measurementClientId` para reconciliar la acción con la alerta local.

PUT `/actions/{clientId}` recibe el mismo contrato completo; la actualización de estado `VALIDADA` y `validatedBy` preserva la lógica actual de la aplicación.


## User & Authentication Service — base URL `/api/` (puerto 8083)

Este servicio replica los roles, correos demo y asignaciones de granjas del `UserSession.kt` Android.

### Login

`POST /auth/login` (público):

```json
{
  "email": "operario@demo.cl",
  "password": "Demo123"
}
```

Devuelve `token`, `tokenType`, `expiresInSeconds` y `user`. El objeto `user` incluye `email`, `role`, `assignedFarms`, `canRegisterMeasurements`, `canRegisterActions` y `canValidateActions`.

### Perfil

`GET /auth/me` requiere `Authorization: Bearer <token>` y devuelve el usuario asociado al JWT.

### Administración de usuarios

`GET /users`, `GET /users/{id}`, `POST /users`, `PUT /users/{id}` y `DELETE /users/{id}` requieren JWT de rol `JEFATURA`. El JSON para crear una cuenta es:

```json
{
  "email": "operario06@demo.cl",
  "password": "Clave123",
  "role": "OPERARIO",
  "assignedFarms": ["Granja Norte"]
}
```

En Android, guardar el JWT junto al correo y rol en DataStore y agregarlo como encabezado Bearer en las solicitudes autenticadas. Base URL emulador: `http://10.0.2.2:8083/api/`.


## Seguridad compartida JWT

Los tres servicios utilizan el mismo `JWT_SECRET` y el algoritmo HS512. User Service incluye en el token el `role` y `assignedFarms`. Measurement Service y Corrective Action Service validan firma, expiración, rol y granjas asignadas de forma independiente. Tras actualizar User Service, cerrar la sesión Android y volver a iniciar sesión para recibir un token con `assignedFarms`.

### Reglas de autorización

- Sin token o token inválido: HTTP 401.
- Token válido sin permisos para la operación: HTTP 403.
- `/api/health` permanece público. Los endpoints de negocio requieren Bearer JWT.
- OPERARIO y SUPERVISOR pueden crear mediciones/acciones en granjas asignadas. JEFATURA consulta todas las granjas; AUDITOR consulta solo las granjas asignadas. Ambos son de solo lectura.
- En mediciones, un OPERARIO modifica/elimina solo las que creó; SUPERVISOR puede modificar/eliminar mediciones de sus granjas.
- En acciones, el responsable puede modificar/eliminar una acción pendiente; SUPERVISOR puede validar acciones pendientes o eliminarlas en sus granjas. JEFATURA y AUDITOR solo consultan.
- `farm` ahora forma parte de `CorrectiveActionRequest` para aplicar la autorización por granja en el servicio de acciones. Android debe incluir la granja de la alerta/medición asociada en el payload.

El secreto predeterminado está destinado solo a desarrollo local. Si se cambia `JWT_SECRET`, se debe configurar exactamente el mismo valor en los tres microservicios y reiniciarlos. No publicar el secreto en GitHub.
