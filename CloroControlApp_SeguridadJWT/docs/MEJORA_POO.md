# Mejora conservadora de POO

## Objetivo
Fortalecer la evidencia de programación orientada a objetos exigida por la rúbrica manteniendo la arquitectura MVVM y las tecnologías del proyecto. La incorporación del cuarto rol sí requiere que User Service también lo reconozca.

## Cambio realizado
Se agregó `RolePolicy`, una clase abstracta del dominio/modelo con cuatro implementaciones concretas privadas:

- `OperarioPolicy`
- `SupervisorPolicy`
- `JefaturaPolicy`
- `AuditorPolicy`

Cada implementación define las capacidades y las granjas predeterminadas de su rol. `RolePolicy.forRole()` devuelve una implementación según el `UserRole`, y el resto de la aplicación consume sus propiedades abstractas. Esto demuestra:

- **Abstracción:** `RolePolicy` declara las capacidades que todo rol debe definir.
- **Herencia:** las políticas concretas heredan de `RolePolicy`.
- **Polimorfismo:** `forRole()` devuelve el tipo base y las propiedades se resuelven según la implementación concreta.
- **Encapsulamiento:** las clases concretas son privadas y las reglas quedan centralizadas.

## Integración
`UserSession` conserva sus parámetros y propiedades públicas. Sus valores predeterminados ahora se obtienen desde la política correspondiente. `SessionStore` usa la misma política como respaldo cuando no hay permisos guardados. Los permisos que llegan explícitamente desde el backend siguen teniendo prioridad.

## Compatibilidad preservada
- No se agregaron dependencias, frameworks, bases de datos ni servicios.
- Se conservaron los valores `OPERARIO`, `SUPERVISOR` y `JEFATURA`; se añadió `AUDITOR`.
- No se modificaron endpoints, DTO, tablas Room ni navegación.
- Se mantuvieron las reglas de permisos que ya estaban definidas.

## Pruebas agregadas
`RolePolicyTest` verifica los permisos y granjas predeterminadas de los cuatro roles, además de su integración con `UserSession`.

## Verificación pendiente
En esta copia no se pudo ejecutar Gradle porque el paquete no incluye `gradlew`, `gradlew.bat` ni `gradle-wrapper.jar`, y el entorno no dispone del comando `gradle`. Ejecutar desde Android Studio `testDebugUnitTest` y luego compilar/ejecutar la app antes de reemplazar la versión que ya funciona.


## Cuarto rol: Auditor

Se incorporó `AUDITOR` como perfil de solo lectura. Puede consultar la información de las granjas asignadas (por defecto, las tres granjas), pero no puede registrar mediciones, crear acciones correctivas ni validar/cerrar alertas. Su política está encapsulada en `AuditorPolicy` y se resuelve mediante `RolePolicy.forRole`, manteniendo el diseño polimórfico.

La app reconoce el nombre de rol `AUDITOR` que debe entregar User Service. El backend de microservicios no está incluido en este ZIP, por lo que también se debe habilitar este rol en el servicio de autenticación y asignarlo a una cuenta real antes de probar el inicio de sesión. Las cuentas `auditor@demo.cl` y `auditor02@demo.cl` a `auditor05@demo.cl` son referencias locales; no crean usuarios en el servidor.
