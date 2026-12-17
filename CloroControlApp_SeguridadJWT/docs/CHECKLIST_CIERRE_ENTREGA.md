# Checklist de cierre — CloroControl

## Preparación del entorno
- [ ] Completar Gradle Wrapper: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`.
- [ ] Android Studio con JDK 17.
- [ ] Android SDK Platform 36 instalado.
- [ ] Sincronización Gradle sin errores.

## Compilación y pruebas
- [ ] `assembleDebug` exitoso.
- [ ] `testDebugUnitTest` exitoso.
- [ ] Informe JaCoCo generado y porcentaje real comprobado.
- [ ] Pruebas instrumentadas ejecutadas en emulador.
- [ ] APK instalado y probado en teléfono físico.

## Funcionalidad
- [ ] Login válido e inválido.
- [ ] Persistencia y cierre de sesión.
- [ ] CRUD mediciones.
- [ ] CRUD acciones correctivas.
- [ ] Modo offline y sincronización posterior.
- [ ] Reintentos sin duplicados.
- [ ] JSONPlaceholder.
- [ ] GPS, cámara/galería y notificaciones.
- [ ] Cuarto rol `AUDITOR` reconocido por User Service, JWT y servicios protegidos; probar permisos en backend y app.
- [ ] Perfil editable, registro y recuperación de contraseña conectados a endpoints reales exigidos por la pauta.

## Backend y seguridad
- [ ] Los tres servicios levantan correctamente.
- [ ] Los tres servicios validan JWT donde corresponda.
- [ ] Autorización por rol y granja comprobada en servidor.
- [ ] CRUD remoto probado contra MariaDB.
- [ ] URLs configuradas para emulador y teléfono físico.

## Entrega
- [ ] README actualizado.
- [ ] GitHub público con commits atribuibles a cada integrante.
- [ ] Trello con tareas y estados reales.
- [ ] APK firmado verificado.
- [ ] Keystore `.jks` resguardado y entregado por canal seguro.
