# Revisión y mejoras conservadoras — DSY1105

## Alcance de esta revisión

Se trabajó sobre la copia `CloroControl_Cuarto_Rol_Auditor.zip`. Se mantuvieron el nombre del proyecto, `namespace`, `applicationId`, paquetes, nombres de clases, rutas, servicios y dependencias existentes. No se incorporaron frameworks, bases de datos ni dependencias nuevas.

## Cambios aplicados

1. **Permisos opcionales en la respuesta de autenticación:** `RemoteUserDto` ahora distingue entre un permiso omitido por el backend (`null`) y un permiso denegado explícitamente (`false`).
2. **Valores de respaldo por rol:** `AuthRepository` utiliza `RolePolicy` solo cuando el backend omite granjas o permisos. Los valores explícitos del servidor siguen siendo autoritativos.
3. **Compatibilidad de sesión persistida:** `SessionStore` recupera las granjas predeterminadas del rol cuando una sesión antigua no contiene esa preferencia.
4. **Mensajes de permisos:** los formularios de medición y acción muestran el nombre real del rol, en vez de atribuir siempre la restricción a Jefatura.
5. **Pruebas unitarias:** se añadieron casos para el fallback de Auditor y para confirmar que un `false` explícito del backend no se reemplaza por permisos locales.

## Límites que no se deben confundir con tareas completadas

- El backend está incluido como archivo RAR. En este entorno se pudo identificar su estructura, pero no extraer sus fuentes porque no hay extractor RAR compatible disponible. Por lo tanto, no se modificaron los microservicios ni se puede confirmar que el User Service acepte `AUDITOR`.
- No se implementaron endpoints de registro, recuperación de contraseña ni edición de perfil: primero hay que revisar el contrato real del User Service para no inventar rutas ni romper compatibilidad.
- No se modificaron los flujos CRUD, sincronización offline, Room, Retrofit, navegación ni configuración de compilación.
- La cobertura del 80%, el APK firmado y la integración real deben comprobarse ejecutando el proyecto.

## Verificación disponible

- Revisión estática de los archivos modificados y referencias a los DTO.
- ZIP final validado estructuralmente.
- No fue posible ejecutar Gradle: el proyecto no incluye `gradlew`, `gradlew.bat` ni `gradle-wrapper.jar`, y el entorno no tiene Gradle instalado.
- En consecuencia, no se afirma que compile ni que las pruebas pasen. La verificación final debe realizarse en Android Studio con JDK 17 y Android SDK Platform 36.

## Pasos de verificación en Android Studio

1. Abrir la carpeta `CloroControl_Trabajo`.
2. Sincronizar Gradle y revisar cualquier error de resolución de dependencias.
3. Ejecutar `testDebugUnitTest`.
4. Ejecutar `assembleDebug`.
5. Probar login con los cuatro roles y comprobar permisos en UI y backend.
6. Probar CRUD, modo offline, sincronización, API externa y recursos nativos.
7. Generar el reporte JaCoCo y comprobar el porcentaje de cobertura de lógica.
