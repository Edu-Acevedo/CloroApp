# Arquitectura offline-first — CloroControl

## Objetivo

Las pantallas deben funcionar con conexión intermitente. Room conserva mediciones, alertas y acciones correctivas; WorkManager sincroniza los eventos con los microservicios cuando Android detecta conectividad.

## Flujo local

```text
Compose Screen
    ↓ eventos
ViewModel + StateFlow
    ↓
ChlorineRepository
    ↓ transacción Room
SQLite (measurements, alerts, corrective_actions, sync_queue)
    ↓
La UI observa Flow/StateFlow y se actualiza
```

## Flujo remoto con Retrofit

```text
LoginScreen
    ↓
AuthViewModel
    ↓ Retrofit UserApi
User Service :8083 /api/auth/login
    ↓ JWT + UserResponse
SessionStore / DataStore

BearerTokenInterceptor
    ├── Measurement Service :8081
    ├── Corrective Action Service :8082
    └── User Service :8083
```

Las direcciones de emulador usan `10.0.2.2`. La API externa JSONPlaceholder usa HTTPS y un cliente Retrofit sin el token propio de CloroControl.

## Sincronización

```text
Registro offline
    ↓
Room guarda el dato + evento de sync_queue en la misma transacción
    ↓
SyncScheduler crea trabajo con NetworkType.CONNECTED
    ↓
WorkManager ejecuta MeasurementSyncWorker
    ↓
Retrofit MeasurementApi / CorrectiveActionApi
    ↓ HTTP satisfactorio
Marcar sincronizado y eliminar evento de sync_queue
    ↓
GET measurements + GET actions
    ↓
Fusionar resultados remotos en Room
    ↓
Compose muestra Room
```

WorkManager programa una revisión periódica de 15 minutos; el sistema Android decide el momento exacto de ejecución. Las reejecuciones utilizan backoff exponencial.

## Reglas de integridad

1. Las mediciones originales se mantienen como registros inmutables; las verificaciones son nuevas mediciones.
2. Medición, alerta y evento de sincronización se escriben dentro de una transacción local.
3. La acción correctiva, su medición de verificación y eventos se guardan localmente antes de usar la red.
4. Los errores de red no eliminan elementos pendientes de la cola.
5. `clientId` es el identificador lógico idempotente compartido con Spring Boot.
6. Solo Supervisor puede validar localmente; la alerta se cierra si existe acción pendiente y la verificación está entre 3,00 y 5,00 ppm.
7. Las verificaciones fuera de rango también quedan en el historial y pueden generar otra alerta.

## Persistencia

| Componente | Uso |
|---|---|
| Room `measurements` | Mediciones originales y verificaciones |
| Room `alerts` | Desviaciones y estado de seguimiento |
| Room `corrective_actions` | Acción, responsable, valor verificado, evidencia y validación |
| Room `sync_queue` | Eventos pendientes, JSON, intentos y último error |
| DataStore `clorocontrol_session` | Correo, rol, JWT, permisos y granjas asignadas |
| `filesDir/evidence` | Copias privadas de fotos |
| MariaDB | Persistencia remota por esquema/servicio |

## Contratos Retrofit

| Cliente | Endpoints |
|---|---|
| `UserApi` | `POST auth/login`, `GET auth/me` |
| `MeasurementApi` | `GET measurements`, `GET measurements/{clientId}`, `POST`, `PUT`, `DELETE` |
| `CorrectiveActionApi` | `GET actions`, `GET actions/{clientId}`, `POST`, `PUT`, `DELETE` |
| `ExternalApi` | `GET posts` en JSONPlaceholder |

Los DTO están en `data/remote/dto/ApiDtos.kt`; sus nombres se alinean con los DTO Java de los microservicios.

## Seguridad: alcance actual

Android guarda el JWT y lo adjunta con `Authorization: Bearer`. User Service valida el token en sus rutas protegidas. Los controladores de Measurement Service y Corrective Action Service del backend entregado aún deben integrar validación JWT y reglas de autorización en el servidor. Por tanto, el interceptor del cliente no reemplaza la seguridad del backend.

## Evidencia fotográfica

La cámara/galería copia la imagen a almacenamiento privado. La sincronización envía el indicador de evidencia y su origen, pero no transmite el binario fotográfico a otros dispositivos.
