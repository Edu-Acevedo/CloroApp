# Trazabilidad de las correcciones de retroalimentación

| Observación recibida | Cambio realizado | Archivos principales | Evidencia pendiente |
|---|---|---|---|
| La clave y los campos de medición se validaban dentro de ViewModel. | Se centralizó la validación de correo, contraseña, granja, galpón, punto, ubicación, descripción y ppm en `FormValidators`. | `domain/FormValidators.kt`, `ui/viewmodel/AuthViewModel.kt`, `ui/viewmodel/MeasurementFormViewModel.kt`, `ui/viewmodel/ActionFormViewModel.kt` | Ejecutar las pruebas unitarias y capturar errores en los formularios. |
| No había transiciones entre pantallas. | Se añadieron transiciones de desvanecimiento y desplazamiento a `NavHost`, con configuración inversa para volver. | `ui/navigation/AppNavigation.kt`, `app/build.gradle.kts` | Video/captura del recorrido por las rutas. |
| La app solo accedía a cámara; no GPS ni notificaciones. | Se agregó ubicación actual mediante GPS/proveedor de red, y notificación local al generarse una alerta. | `data/location/DeviceLocationProvider.kt`, `data/notifications/AlertNotificationManager.kt`, `CloroControlApplication.kt`, `MeasurementFormScreen.kt`, `AndroidManifest.xml` | Probar permisos, coordenadas y notificación en dispositivo real. |
| El campo ubicación era solo texto escrito. | Se agregó botón para obtener coordenadas actuales; el contenido se conserva en el campo ubicación junto al registro. También puede usarse ubicación manual. | `MeasurementFormScreen.kt`, `MeasurementFormViewModel.kt`, `DeviceLocationProvider.kt` | Verificar coordenadas reales con servicios de ubicación activos. |
| README indicaba que el tablero estaba pendiente. | Se preparó la distribución de tareas de ambos integrantes, el plan del tablero y archivo CSV de tarjetas. Se inicializó Git local. | `PLAN_TRELLO.md`, `TABLERO_TRELLO.csv`, `.git/` | Crear tablero Trello y repo remoto; asignar nombres reales y registrar commits auténticos. |

**Importante:** el código y el material preparatorio están en el ZIP; las pruebas en hardware y las acciones de colaboración en las cuentas externas siguen requiriendo participación del equipo.
