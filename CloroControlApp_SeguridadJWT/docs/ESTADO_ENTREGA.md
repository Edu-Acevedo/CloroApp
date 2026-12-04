# Estado de la integración Android — Retrofit

## Implementado en el código fuente

- Dependencias Retrofit 3, Gson y OkHttp.
- URLs de los tres microservicios y JSONPlaceholder como BuildConfig fields.
- Interfaces Retrofit para Users, Measurements, Corrective Actions y API externa.
- DTO compatibles con los contratos publicados por los controladores Spring Boot.
- Login remoto mediante User Service y persistencia de JWT/roles/permisos/granjas en DataStore.
- Interceptor Bearer para llamadas a servicios internos.
- WorkManager migrado de HttpURLConnection a Retrofit sin quitar Room ni la cola offline.
- Pantalla Compose de publicaciones JSONPlaceholder para demostrar API externa.
- Menús/pantallas de medición y acción consumen permisos y granjas de la sesión remota.

## No verificado en este entorno

- No se ejecutó `assembleDebug` ni `testDebugUnitTest`: esta sesión no dispone de Android SDK/Gradle y el ZIP original tampoco incluía los lanzadores del Gradle Wrapper.
- La aplicación debe sincronizar Gradle y compilarse en Android Studio del equipo.
- La conectividad real Android → Spring Boot debe probarse con los tres servicios levantados.
- Debe comprobarse el envío/recepción de mediciones y acciones desde WorkManager y su aparición en MariaDB.
- Debe generar y revisar un informe de cobertura; no se afirma todavía el 80%.

## Limitación de seguridad del backend actual

El frontend adjunta JWT. User Service valida JWT para endpoints autenticados. Los microservicios de mediciones y acciones aún deben incorporar validación JWT y autorización de servidor. El encabezado que envía Retrofit no asegura por sí solo estos dos endpoints.

## Próxima secuencia de validación

1. Sync Gradle y Build → Make Project.
2. Ejecutar la app con backend y XAMPP activos.
3. Iniciar sesión con cada uno de los tres roles.
4. Abrir API externa y comprobar JSONPlaceholder.
5. Registrar medición y revisar cola/tabla MariaDB.
6. Registrar y validar acción correctiva y comprobar su persistencia.
7. Repetir escenario offline-first.
8. Ampliar pruebas de Repository, ViewModel, corrutinas y Compose UI según Guía 16.
