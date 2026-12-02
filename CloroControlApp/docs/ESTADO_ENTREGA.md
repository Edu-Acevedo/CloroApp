# Estado de preparación — Correcciones Nota 3

Fecha de preparación: 1 de diciembre de 2026.

## Cambios aplicados al código

- [x] Se centralizaron en `FormValidators` las reglas de correo, contraseña, granja, galpón, punto, ubicación, descripción y nivel de cloro.
- [x] `MeasurementFormViewModel` utiliza `FormValidators` para todos los campos del formulario de medición; `AuthViewModel` usa el validador común para la clave.
- [x] Se ampliaron las pruebas unitarias de `FormValidators` para campos obligatorios, formato, límites y pertenencia de punto/granja.
- [x] `NavHost` incorpora transiciones animadas de entrada, salida y retorno.
- [x] Se agregó solicitud de permisos de ubicación y obtención de coordenadas actuales del teléfono mediante proveedores Android GPS/red. Se guardan en el campo de ubicación de la medición.
- [x] Se agregó solicitud del permiso de notificaciones en Android 13+ y canal de notificaciones locales.
- [x] Al guardar una medición en advertencia o crítica se emite una notificación con severidad, granja, punto y lectura.
- [x] Se corrigió la URL del emulador para el backend local en puerto 6767 y el servidor permite conexiones desde la red local de pruebas.
- [x] Se preparó un plan de colaboración con tareas asignadas a Integrante A y B, más CSV de tarjetas para Trello.
- [x] Se inicializó el repositorio Git local sin commits ni remoto, para que los integrantes configuren sus identidades y publiquen cambios auténticos.

## Comprobaciones ejecutadas en este entorno

- [x] `node --check backend/server.js`: sintaxis del servidor correcta.
- [x] `npm test` dentro de `backend`: prueba automatizada del backend aprobada.
- [x] Compilación aislada y comprobaciones rápidas de `FormValidators` junto a `ChlorineRules`: aprobadas con `kotlinc`.
- [x] Archivos XML del manifiesto y recursos vectoriales: estructura XML válida.
- [ ] Build Android (`assembleDebug`): no ejecutado; el entorno no dispone de Android SDK ni Gradle instalado y el ZIP original no incluía los archivos lanzadores del Gradle Wrapper.
- [ ] Pruebas JUnit Android (`testDebugUnitTest`): pendientes de ejecutar desde Android Studio.
- [ ] Prueba de ubicación GPS/red en teléfono o emulador: pendiente.
- [ ] Prueba de permiso concedido/denegado de ubicación: pendiente.
- [ ] Prueba de notificación Android en dispositivo: pendiente.
- [ ] Prueba visual de transiciones entre pantallas: pendiente.
- [ ] Prueba manual completa y capturas para rúbrica: pendiente.
- [ ] Crear el repositorio GitHub remoto, invitar al equipo/docente y crear tablero Trello real: pendiente porque requiere acceso a las cuentas del equipo.

## Límites que deben conservarse

1. La ubicación se obtiene desde el dispositivo únicamente cuando el usuario concede permiso y el servicio de ubicación está disponible. La app permite escribir una ubicación manualmente si no autoriza el permiso.
2. En Android 13 o superior, si el usuario deniega las notificaciones, la medición y la alerta se guardan igualmente; simplemente no se muestra la notificación del sistema.
3. El servidor Node es de desarrollo y escucha en la red local para permitir pruebas desde el teléfono. No usar datos reales ni exponerlo a Internet: no dispone de autenticación ni HTTPS.
4. La autenticación y los perfiles siguen siendo demostrativos; no corresponden a un sistema productivo.
5. Los commits, asignaciones, capturas y participación de cada integrante deben ser reales. Los marcadores A/B se deben reemplazar por los nombres de la pareja.

## Próximos pasos del equipo

1. Abrir `CloroControlApp` en Android Studio, sincronizar Gradle y ejecutar `testDebugUnitTest` y `assembleDebug`.
2. Ejecutar los casos nuevos de GPS, notificaciones y navegación descritos en `PRUEBAS_MANUALES.md`.
3. Completar nombres reales en `PLAN_TRELLO.md`, crear el tablero Trello y copiar las tarjetas de `TABLERO_TRELLO.csv`.
4. Crear el repositorio remoto GitHub, vincularlo con `git remote add origin`, hacer commits individuales y registrar las evidencias.
