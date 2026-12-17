# Informe de revisión y mejoras conservadoras — CloroControl

Fecha de preparación: 17-12-2026

## Alcance de esta entrega

Se preparó una copia de trabajo del proyecto Android existente, conservando su estructura MVVM, Kotlin, Jetpack Compose, Room, DataStore, WorkManager y Retrofit. No se reemplazó la arquitectura ni se eliminaron funcionalidades.

**Importante:** esta entrega no debe considerarse una compilación nueva ni una certificación de funcionamiento. En el entorno de preparación no están disponibles Android SDK ni Gradle y el proyecto recibido no contiene `gradle-wrapper.jar`, `gradlew` ni `gradlew.bat`. Por ello no fue posible ejecutar `assembleDebug`, `testDebugUnitTest` ni regenerar JaCoCo.

## Qué se comprobó en los archivos

- El proyecto contiene las capas `data`, `domain`, `model`, `ui`, `viewmodel` y `navigation`.
- Persistencia local mediante Room y preferencias de sesión mediante DataStore.
- Sincronización programada mediante WorkManager.
- Clientes Retrofit para los servicios propios y JSONPlaceholder.
- Pruebas unitarias distribuidas en repositorios, DTO, validadores, sesión y ViewModels.
- Existe un APK en `app/release/app-release.apk`; se conserva tal como venía en el proyecto. No se volvió a compilar ni se verificó criptográficamente su firma en este entorno.
- El modelo de roles encontrado en Android contiene tres roles: `OPERARIO`, `SUPERVISOR` y `JEFATURA`. No se agregó un cuarto rol inventado porque sus permisos y su correspondencia con el backend deben definirse primero.
- La documentación del proyecto presenta una discrepancia sobre la seguridad de los microservicios de mediciones y acciones: una sección describe validación de JWT y otra advierte que aún debe incorporarse. Hasta revisar y probar el código backend real, se considera **pendiente de verificación**. Enviar un Bearer token desde Android no demuestra que el servidor lo valide.

## Cambios aplicados en esta preparación

1. Se incorporó este informe para dejar trazabilidad del alcance y de las limitaciones.
2. Se agregó una matriz de validación previa a la entrega.
3. Se conservaron las fuentes, pruebas y APK que venían en el proyecto.
4. No se alteraron autenticación, permisos, esquema Room, cola offline ni contratos Retrofit, porque no se pudo ejecutar la batería de pruebas para detectar regresiones.

## Pendientes prioritarios antes de declarar la app terminada

### Bloqueantes de validación
- Restaurar el Gradle Wrapper completo (`gradlew`, `gradlew.bat` y `gradle/wrapper/gradle-wrapper.jar`) desde una distribución confiable o generarlo en Android Studio.
- Abrir con Android Studio usando JDK 17 y Android SDK Platform 36.
- Ejecutar `assembleDebug` y `testDebugUnitTest`.
- Generar el informe JaCoCo y comprobar el porcentaje real de cobertura lógica. No declarar 80%/86% sin el reporte.
- Instalar y probar el APK en emulador y teléfono físico.

### Funcionalidad y rúbrica
- Confirmar con la pauta si el cuarto rol es obligatorio y obtener su nombre/permisos desde el diseño del backend antes de implementarlo.
- Revisar si el backend realmente ofrece registro, recuperación de contraseña y actualización de perfil. No crear pantallas desconectadas de endpoints.
- Verificar JWT y autorización por rol/granja en los tres microservicios, especialmente Measurements y Corrective Actions.
- Probar CRUD remoto y local, sincronización online/offline, reintentos y prevención de duplicados.
- Acreditar GitHub, commits por integrante y tablero Trello con evidencia.

## Matriz de pruebas manuales

| Área | Caso mínimo | Evidencia esperada |
|---|---|---|
| Inicio de sesión | Credenciales válidas e inválidas | Sesión o error controlado |
| Sesión | Cerrar y volver a abrir app | Estado coherente y token persistido |
| Mediciones | Crear, consultar, editar y eliminar | Room y backend coherentes |
| Acciones | Crear, consultar, editar y eliminar | Room y backend coherentes |
| Offline | Crear sin conectividad | Registro local y evento en cola |
| Reintento | Recuperar conectividad | Evento enviado sin duplicar |
| Autorización | Token ausente/expirado y rol sin permiso | Rechazo del servidor |
| API externa | Consultar JSONPlaceholder | Datos o error controlado |
| Recursos nativos | GPS, cámara/galería y notificaciones | Permisos y flujo comprobados |
| Cobertura | Ejecutar suite completa | Reporte JaCoCo verificable |

## Comandos de validación en el equipo

Desde la raíz del proyecto, una vez restaurado el wrapper:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport
```

En Windows:

```powershell
.\\gradlew.bat assembleDebug
.\\gradlew.bat testDebugUnitTest
.\\gradlew.bat createDebugUnitTestCoverageReport
```

## Criterio para cerrar la entrega

La app se podrá marcar como terminada cuando compile, pase las pruebas, demuestre la cobertura requerida, ejecute los flujos con los tres microservicios y tenga evidencias de autorización, sincronización, recursos nativos y APK firmado. Esta preparación no sustituye esas verificaciones.
