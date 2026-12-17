# Integración Retrofit — CloroControl

## Dependencias

En `app/build.gradle.kts` se agregaron:

- `com.squareup.retrofit2:retrofit:3.0.0`
- `com.squareup.retrofit2:converter-gson:3.0.0`
- `com.squareup.okhttp3:okhttp:4.12.0`

Se conserva el resto de dependencias existentes, incluido Room, DataStore y WorkManager.

## Archivos agregados

| Archivo | Responsabilidad |
|---|---|
| `data/remote/dto/ApiDtos.kt` | JSON de login, usuario, medición, acción y post externo |
| `data/remote/UserApi.kt` | Login y perfil autenticado |
| `data/remote/MeasurementApi.kt` | CRUD Retrofit de mediciones |
| `data/remote/CorrectiveActionApi.kt` | CRUD Retrofit de acciones |
| `data/remote/ExternalApi.kt` | GET posts JSONPlaceholder |
| `data/remote/BearerTokenInterceptor.kt` | Lee JWT desde DataStore y agrega encabezado Bearer |
| `data/remote/CloroApiServices.kt` | Crea los cuatro clientes Retrofit |
| `ui/viewmodel/ExternalPostsViewModel.kt` | Estado, carga y errores del servicio externo |
| `ui/screen/ExternalPostsScreen.kt` | Presenta publicaciones externas en Compose |

## Cambios en archivos existentes

- `build.gradle.kts`: URLs de los servicios 8081, 8082, 8083 y JSONPlaceholder.
- `SessionStore.kt`: ahora persiste JWT, rol, granjas y permisos.
- `UserSession.kt`: incorpora token/permisos/asignaciones devueltas por backend, conservando valores por defecto para pruebas del modelo.
- `AuthViewModel.kt`: deja de validar cuentas de forma local y llama a User Service.
- `CloroControlApplication.kt`: crea los clientes Retrofit una sola vez mediante lazy.
- `AppNavigation.kt` y `AppRoutes.kt`: conectan la pantalla API externa y pasan UserApi a AuthViewModel.
- `MeasurementSyncWorker.kt`: reemplaza `HttpURLConnection`/JSON manual por Retrofit + Gson para POST, PUT y GET; conserva el orden, `clientId`, Room y cola.
- `CloroControlHttpApi.kt`: eliminado porque ya no se utiliza.
- Pantallas de mediciones/alertas: consumen flags de permisos recibidos desde el servidor.

## Flujo de autenticación

1. `AuthViewModel.signIn()` valida el formato local de correo/contraseña.
2. `UserApi.login()` realiza `POST /api/auth/login`.
3. El servidor responde con JWT, rol, granjas y permisos.
4. `AuthViewModel` crea `UserSession` y lo guarda mediante `SessionStore`.
5. `BearerTokenInterceptor` obtiene el token de DataStore y agrega `Authorization: Bearer <token>` a los servicios internos.
6. Al cerrar sesión, se eliminan token y datos de sesión.

## Flujo de sincronización

`MeasurementSyncWorker` convierte JSON de la cola a `MeasurementRequestDto` o `CorrectiveActionRequestDto` usando Gson. Luego usa los clientes Retrofit. Los GET devuelven listas tipadas y se fusionan con Room. Se conserva evidencia local de otro dispositivo porque una URI local no es compartible.

## API externa

La pantalla `API externa` en el menú lateral consulta `https://jsonplaceholder.typicode.com/posts`. Se utiliza un cliente OkHttp separado, sin el JWT de CloroControl. Los datos se presentan para demostrar el consumo externo y no se almacenan ni se mezclan con datos operacionales.


### Seguridad y granja de acciones

El backend valida que el JWT incluya rol y granjas asignadas. Las solicitudes de acciones correctivas incluyen `farm`; el Worker la obtiene desde la medición relacionada, incluso para eventos antiguos que todavía no guardaban ese campo en su payload.
