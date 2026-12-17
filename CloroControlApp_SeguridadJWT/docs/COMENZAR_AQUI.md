# Comenzar aquí — CloroControl Android + Retrofit

## 1. Abrir Android

1. Extrae el ZIP.
2. En Android Studio selecciona **Open** y abre la carpeta raíz que contiene `settings.gradle.kts`.
3. Configura JDK 17 y Android SDK Platform 36.
4. Ejecuta **File → Sync Project with Gradle Files**.
5. Ejecuta **Build → Make Project** antes de iniciar la aplicación.

Se mantienen AGP 8.13.2, compileSdk 36 y las versiones compatibles de Navigation/Lifecycle que ya usaba el proyecto.

## 2. Preparar backend y base de datos

1. Inicia XAMPP; el equipo utiliza MariaDB en puerto 3307.
2. Comprueba en phpMyAdmin que existan `clorocontrol_measurements`, `clorocontrol_actions` y `clorocontrol_users`.
3. Abre el proyecto independiente `CloroControlMicroservicios` en IntelliJ IDEA.
4. Ejecuta Measurement Service (8081), Corrective Action Service (8082) y User Service (8083).
5. Comprueba `/api/health` en cada servicio desde el navegador del computador.

## 3. Configurar URLs en Android

En `app/build.gradle.kts`:

- Measurements: `http://10.0.2.2:8081/api/`
- Actions: `http://10.0.2.2:8082/api/`
- Users: `http://10.0.2.2:8083/api/`
- External API: `https://jsonplaceholder.typicode.com/`

`10.0.2.2` funciona con el emulador Android. En un teléfono físico reemplázalo por la IP LAN del computador que ejecuta los servicios, en los cuatro `buildConfigField` internos (solo los tres URLs locales; la API externa permanece HTTPS). Mantén ambos dispositivos en la misma red y permite los puertos 8081–8083 en el firewall si Windows lo solicita.

## 4. Iniciar sesión

La app consulta `POST /api/auth/login` en User Service. Todas las cuentas demo utilizan `Demo123`:

- `operario@demo.cl`
- `supervisor@demo.cl`
- `jefatura@demo.cl`
- `auditor@demo.cl` (requiere habilitar AUDITOR en User Service)

La app incluye referencias locales para 20 cuentas (cinco por rol). Para probar inicio de sesión real, User Service debe tener creadas las cuentas y aceptar los cuatro valores de rol. Las cuentas Auditor locales no se crean automáticamente en el backend. El backend devuelve JWT, rol, permisos y granjas asignadas; Android los guarda en DataStore. Las sesiones guardadas por versiones anteriores no incluían JWT, por lo que puede ser necesario iniciar sesión nuevamente tras instalar esta versión.

## 5. Probar Retrofit

1. Inicia sesión y comprueba que ingresa al panel.
2. Abre el menú lateral → **API externa**. Deben aparecer publicaciones de JSONPlaceholder y funcionar el botón Actualizar.
3. Registra una medición de prueba. Debe guardarse en Room aunque no haya conexión y entrar a la cola.
4. Con los microservicios activos, permite que WorkManager procese la cola.
5. Consulta `GET http://localhost:8081/api/measurements` en el computador y confirma el nuevo `clientId`.
6. Registra una acción correctiva cuando exista una alerta; confirma que llegue al puerto 8082.
7. Comprueba en phpMyAdmin las tablas de cada base de datos.

## 6. Problemas frecuentes

- **Connection refused:** confirma que el servicio correspondiente sigue ejecutándose y que el puerto es el indicado.
- **Funciona en Chrome del PC, pero no en el emulador:** usa `10.0.2.2`, no `localhost` ni `127.0.0.1` desde Android.
- **Teléfono físico:** utiliza la IP LAN del computador y comprueba firewall/red.
- **401 en login:** comprueba correo/contraseña y que User Service 8083 esté activo.
- **401 al sincronizar:** el token puede haber expirado; vuelve a iniciar sesión. Los servicios 8081/8082 del backend actual aún deben implementar verificación JWT del lado servidor.
- **No sincroniza inmediatamente:** WorkManager está condicionado por conectividad y su ejecución la administra Android; también existe sincronización periódica.

## 7. Consideraciones

- No eliminar Room, `sync_queue` ni WorkManager: forman parte del diseño offline-first.
- No enviar datos personales reales; todas las cuentas y datos de demostración son ficticios.
- La evidencia fotográfica se conserva localmente; actualmente solo se sincroniza el indicador/origen de evidencia.
- No marcar cobertura mínima del 80% sin generar y revisar un informe real.
