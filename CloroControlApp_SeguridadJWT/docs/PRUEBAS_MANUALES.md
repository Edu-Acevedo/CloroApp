# Plan de pruebas manuales — CloroControl Retrofit

Marcar un caso como aprobado solo después de ejecutarlo en emulador/teléfono y guardar evidencia.

## A. Entorno y autenticación

| ID | Caso | Resultado esperado |
|---|---|---|
| A01 | XAMPP/MariaDB y servicios 8081, 8082, 8083 iniciados | Los tres `/api/health` responden UP |
| A02 | Correo vacío o mal formado | Validación local; no se envía login |
| A03 | Contraseña vacía/corta | Validación local |
| A04 | Credenciales incorrectas | User Service devuelve 401 y Android muestra mensaje |
| A05 | Login Operario | Se guarda token, rol, permisos y granjas devueltas por backend |
| A06 | Login Supervisor | Permiso `canValidateActions` activo según respuesta |
| A07 | Login Jefatura | Permisos de registro/validación desactivados según respuesta |
| A08 | Cerrar sesión | DataStore elimina token y sesión; vuelve al login |
| A09 | Cerrar/reabrir app con sesión válida | Se restaura la sesión guardada |

## B. API externa (Guía 15)

| ID | Caso | Resultado esperado |
|---|---|---|
| B01 | Abrir menú → API externa | Carga lista JSONPlaceholder mediante Retrofit |
| B02 | Actualizar publicaciones | Vuelve a realizar GET y muestra datos |
| B03 | Desactivar Internet y reintentar | Muestra mensaje de error, sin bloquear la app |

## C. Mediciones y Room / WorkManager

| ID | Caso | Resultado esperado |
|---|---|---|
| C01 | Registrar medición con backend activo | Se guarda primero en Room y queda en cola |
| C02 | Worker sincroniza | Se crea registro en MariaDB measurement schema |
| C03 | Reintento del mismo `clientId` | No crea duplicado en backend |
| C04 | Desactivar backend/red antes de sincronizar | El evento permanece pendiente en Room |
| C05 | Recuperar conectividad | Worker reintenta y marca sincronización al confirmar |
| C06 | Descargar mediciones compartidas | Registros remotos se fusionan en Room |

## D. Acciones correctivas

| ID | Caso | Resultado esperado |
|---|---|---|
| D01 | Registrar acción para alerta | Se guarda acción y medición de verificación local |
| D02 | Worker sincroniza | Acción llega a `corrective-action-service` y queda persistida |
| D03 | Supervisor valida acción elegible | PUT actualiza estado y validador en backend |
| D04 | Verificación fuera del rango normal | La alerta no se cierra por la lógica local |
| D05 | Descargar acciones | Se actualizan las acciones locales a partir del GET remoto |

## E. Pruebas de roles y permisos

- Operario: puede registrar mediciones/acciones si el backend devuelve esos permisos.
- Supervisor: puede validar solo cuando `canValidateActions` es verdadero.
- Jefatura: puede consultar, no registrar ni validar.
- Cuenta con asignación limitada: solo ve las granjas de `assignedFarms` devueltas por User Service.

## F. Comprobación de persistencia

En phpMyAdmin revisar los esquemas `clorocontrol_measurements`, `clorocontrol_actions` y `clorocontrol_users`. Confirmar que los registros creados desde Android aparezcan en su esquema correspondiente.

## G. Pendientes de seguridad/backend

Android envía Bearer JWT a los tres servicios propios. En la versión backend actual, User Service valida JWT; Measurement Service y Corrective Action Service todavía necesitan agregar validación JWT y autorización por rol/granja en sus controladores. No marcar seguridad de extremo a extremo completa hasta comprobarlo en los tres servicios.

## H. Testing automatizado

La guía 16 propone pruebas de modelo, Repository con dependencias simuladas, ViewModel/corrutinas, Compose UI y pruebas de integración. Las pruebas iniciales del proyecto no alcanzan por sí solas para afirmar cobertura del 80%; generar el informe de cobertura y documentar resultados reales antes de la entrega.
