# CloroControl Android

Aplicación Android para registrar mediciones de cloro libre, detectar desviaciones y gestionar acciones correctivas en granjas. Esta versión conserva el enfoque **offline-first** y se integra mediante Retrofit con los tres microservicios Spring Boot del proyecto `CloroControlMicroservicios`.

## 1. Tecnologías

- Kotlin, Jetpack Compose y Material 3.
- Arquitectura MVVM con ViewModels y StateFlow.
- Room / SQLite para persistencia local.
- DataStore Preferences para sesión, JWT, rol, permisos y granjas asignadas.
- WorkManager para sincronización con conectividad disponible.
- Retrofit 3 + Gson para consumir los microservicios y una API externa.
- OkHttp Interceptor para adjuntar el encabezado `Authorization: Bearer` a las solicitudes internas.

## 2. Microservicios consumidos

El backend se entrega como un proyecto independiente. Debe estar ejecutándose en el computador y compartir la red con el emulador o teléfono.

| Servicio | Puerto | Base de datos | Responsabilidad |
|---|---:|---|---|
| Measurement Service | 8081 | `clorocontrol_measurements` | CRUD de mediciones |
| Corrective Action Service | 8082 | `clorocontrol_actions` | CRUD de acciones correctivas |
| User & Authentication Service | 8083 | `clorocontrol_users` | Login JWT, perfil y administración de usuarios |

XAMPP/MariaDB se ejecuta en el computador. En el entorno del equipo se configuró MariaDB en el puerto `3307`; ese puerto solo corresponde al backend y nunca se utiliza desde Android.

### Direcciones configuradas

En `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "MEASUREMENTS_BASE_URL", "\"http://10.0.2.2:8081/api/\"")
buildConfigField("String", "ACTIONS_BASE_URL", "\"http://10.0.2.2:8082/api/\"")
buildConfigField("String", "USERS_BASE_URL", "\"http://10.0.2.2:8083/api/\"")
buildConfigField("String", "EXTERNAL_API_BASE_URL", "\"https://jsonplaceholder.typicode.com/\"")
```

`10.0.2.2` es la dirección que utiliza el emulador Android para acceder al computador anfitrión. En un teléfono físico, reemplaza `10.0.2.2` por la IP local (LAN) del computador donde se ejecutan Spring Boot; ambos dispositivos deben estar en la misma red.

La configuración de tráfico HTTP sin cifrar existe solo en el manifiesto `debug`, para desarrollo local. No debe usarse esta configuración para una versión de producción; en producción se debe configurar HTTPS.

## 3. Inicio de sesión

La autenticación ya no se decide localmente en Android. `AuthViewModel` envía correo y contraseña mediante `UserApi.login()` a `POST http://10.0.2.2:8083/api/auth/login`.

El backend devuelve un JWT y los datos del usuario. Android guarda en DataStore:

- correo y rol;
- token JWT;
- granjas asignadas;
- permisos de registro y validación.

El interceptor agrega el token a las solicitudes de los servicios internos. Las cuentas son ficticias y todas usan la contraseña `Demo123`:

- Operarios: `operario@demo.cl`, `operario02@demo.cl` a `operario05@demo.cl`.
- Supervisores: `supervisor@demo.cl`, `supervisor02@demo.cl` a `supervisor05@demo.cl`.
- Jefatura: `jefatura@demo.cl`, `jefatura02@demo.cl` a `jefatura05@demo.cl`.

No utilizar cuentas, contraseñas ni mediciones reales.

## 4. Retrofit y servicios

Los clientes se crean en `data/remote/CloroApiServices.kt`:

- `UserApi`: inicio de sesión y consulta de perfil (`/auth/me`).
- `MeasurementApi`: GET, POST, PUT y DELETE de mediciones.
- `CorrectiveActionApi`: GET, POST, PUT y DELETE de acciones.
- `ExternalApi`: consulta de publicaciones de JSONPlaceholder.

Los DTO de `data/remote/dto/ApiDtos.kt` mantienen los nombres de campos que exponen los controladores Spring Boot. Las pantallas no consumen la API directamente: la UI de datos operacionales continúa observando Room.

La pantalla **API externa** está disponible en el menú lateral. Muestra publicaciones de JSONPlaceholder como evidencia de consumo de una API externa, sin mezclar esos datos con la base local ni con los microservicios de CloroControl.

## 5. Flujo offline-first y sincronización

```text
Compose Screen
    ↓
ViewModel
    ↓
ChlorineRepository
    ↓ transacción local
Room (measurements, alerts, corrective_actions, sync_queue)
    ↓
SyncScheduler / WorkManager
    ↓ cuando hay conectividad
Retrofit + BearerTokenInterceptor
    ├── Measurement Service (8081)
    └── Corrective Action Service (8082)
    ↓ GET de cambios compartidos
Fusionar resultados en Room
    ↓
Compose observa Room
```

- Guardar una medición o acción no depende de Internet.
- Room y la cola `sync_queue` se actualizan en la misma transacción.
- WorkManager procesa eventos en el orden de creación.
- `clientId` permite realizar reintentos sin duplicar el registro remoto.
- Los registros confirmados se marcan como sincronizados y el evento se elimina de la cola.
- Cuando hay red, la app descarga mediciones y acciones compartidas y las fusiona en Room.
- Las fotos permanecen en el almacenamiento privado del dispositivo; se sincroniza el indicador y origen de evidencia, no el archivo binario.

## 6. Endpoints utilizados

| Servicio | Método | Ruta |
|---|---|---|
| Users | POST | `/api/auth/login` |
| Users | GET | `/api/auth/me` |
| Measurements | GET | `/api/measurements` |
| Measurements | GET | `/api/measurements/{clientId}` |
| Measurements | POST | `/api/measurements` |
| Measurements | PUT | `/api/measurements/{clientId}` |
| Measurements | DELETE | `/api/measurements/{clientId}` |
| Actions | GET | `/api/actions` |
| Actions | GET | `/api/actions/{clientId}` |
| Actions | POST | `/api/actions` |
| Actions | PUT | `/api/actions/{clientId}` |
| Actions | DELETE | `/api/actions/{clientId}` |
| JSONPlaceholder | GET | `/posts` |

## 7. Abrir y ejecutar

1. Extrae el ZIP y abre en Android Studio la carpeta que contiene `settings.gradle.kts`.
2. Usa JDK 17 y Android SDK Platform 36.
3. Sincroniza con **File → Sync Project with Gradle Files**.
4. Confirma que XAMPP/MariaDB y los tres microservicios Spring Boot estén iniciados.
5. Inicia un emulador Android (API 26 o superior) o conecta un teléfono configurando las URLs según corresponda.
6. Ejecuta la aplicación.
7. Inicia sesión con una de las cuentas ficticias indicadas arriba.

En el backend, el equipo está utilizando Gradle/Android Studio para la app y Maven/IntelliJ para cada servicio. Las bases de datos se crean previamente desde phpMyAdmin; las tablas las crea Spring Boot mediante JPA.

## 8. Pruebas y cobertura

La suite de pruebas se amplió siguiendo la Guía 16 del profesor. Incluye **83 pruebas unitarias** en `app/src/test` y **2 pruebas instrumentadas** en `app/src/androidTest` (85 en total):

- JUnit 5 + Kotest para reglas, validaciones y aserciones.
- MockK para simular Retrofit, Repository y dependencias de ViewModel.
- `kotlinx-coroutines-test` para controlar operaciones asíncronas.
- Robolectric + Room en memoria para probar persistencia y reglas de `ChlorineRepository`.
- MockWebServer para probar el interceptor Bearer y la conversión JSON de Retrofit.
- JUnit 4 + Compose UI Test para verificar elementos y acciones de la pantalla externa.
- `SessionStoreTest` comprueba persistencia y eliminación de JWT en DataStore.

La cobertura de código está habilitada para `debug`. Consulta `docs/GUIA_TESTING_80.md` para ejecutar las pruebas y generar los informes. **No declarar el 80% alcanzado hasta revisar el porcentaje real en el informe HTML generado en Android Studio.**

## 9. Seguridad y pendientes conocidos

- User Service emite JWT; Measurement Service y Corrective Action Service validan el token y aplican autorización por rol/granja.
- Android guarda la sesión en DataStore y `BearerTokenInterceptor` agrega el encabezado `Authorization: Bearer ...` a las solicitudes de los servicios internos.
- El token tiene una duración definida por User Service; no se implementó renovación automática. Si expira, el usuario debe iniciar sesión nuevamente.
- JSONPlaceholder es una API externa demostrativa y no forma parte de los datos operacionales de CloroControl.
- Las compilaciones, pruebas completas, cobertura real, sincronización end-to-end y pruebas en teléfono deben ejecutarse en el computador del equipo.

## 10. Documentación

- `docs/COMENZAR_AQUI.md`: preparación y orden de ejecución.
- `docs/INTEGRACION_RETROFIT.md`: clases, flujo Retrofit, DTO y JWT.
- `docs/ARQUITECTURA_OFFLINE_FIRST.md`: persistencia y sincronización.
- `docs/PRUEBAS_MANUALES.md`: lista de comprobación.
- `docs/GUIA_TESTING_80.md`: suite de pruebas, ejecución y generación del informe de cobertura.
- `docs/RUBRICA_CHECKLIST.md`: relación con las evaluaciones 4 y 5.
- `docs/PLAN_TRELLO.md` y `docs/TABLERO_TRELLO.csv`: material de planificación.
- `docs/CAMBIOS_RETROALIMENTACION.md`: trazabilidad de correcciones.


## Revisión EFT

Consulta `docs/MEJORAS_REVISION_DSY1105.md` para conocer los cambios conservadores, límites de verificación y pasos pendientes.
