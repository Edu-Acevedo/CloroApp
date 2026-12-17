# Pruebas adicionales de CloroControl

## Alcance de los cambios

Esta actualización agrega exclusivamente pruebas unitarias a `ChlorineRepositoryTest.kt`. No modifica clases de producción, reglas de negocio, configuración de Gradle ni pantallas.

Se agregaron escenarios para:

- Mediciones con cloro excesivo y alertas críticas.
- Acciones correctivas cuya medición de verificación sigue fuera de rango.
- Persistencia de evidencia y contenido del evento de sincronización.
- Validación de alertas inexistentes.
- Validación cuando todavía no existe acción correctiva.
- Rechazo de acciones que ya no están pendientes.
- Conservación de mediciones existentes al inicializar datos demo.
- Encolado de actualización y solicitud de sincronización después de validar una acción.

## Verificación pendiente

El entorno de preparación no dispone de Gradle instalado, del Gradle Wrapper JAR ni de Android SDK. Por ese motivo no fue posible ejecutar `testDebugUnitTest` ni regenerar JaCoCo después de agregar estas pruebas.

El informe JaCoCo incluido originalmente en el proyecto reporta 56,67% de cobertura de líneas en los paquetes de lógica revisados conjuntamente (`domain`, `ui/viewmodel`, `data/repository`, `data/preferences`) y 54,39% de ramas. Esos valores son la referencia previa, no el resultado de esta actualización.

**No se declara alcanzado el 86%.** Para confirmarlo, ejecutar en Android Studio:

1. `:app:testDebugUnitTest`
2. `:app:createDebugUnitTestCoverageReport`
3. Revisar `app/build/reports/coverage/test/debug/index.html`.

La métrica debe calcularse sobre el mismo conjunto de paquetes/clases que el docente considere lógica de la aplicación. No se deben sumar pruebas ni excluir clases solo para inflar el porcentaje.

## Segunda ampliación de pruebas (17-12-2026)

Se agregaron pruebas unitarias sin modificar código de producción:

- `ApiDtosTest`: valores por defecto, campos opcionales y conservación de datos de los DTO de autenticación, mediciones, acciones y API externa.
- `SimulatedChlorineApiTest`: cantidad de datos semilla, distribución por granja, unicidad de códigos, valores no negativos y determinismo.
- `FormValidatorsBoundaryTest`: límites de PPM, valores no finitos, formato de correo, longitud de contraseña, pertenencia a granja/punto y límites de texto.

Estas pruebas amplían escenarios de validación y construcción de datos. No se debe asumir un porcentaje de cobertura objetivo hasta ejecutar JaCoCo en el entorno Android/Gradle del proyecto. Para medir:

```bash
./gradlew testDebugUnitTest createDebugUnitTestCoverageReport
```

Revisar el informe HTML en `app/build/reports/coverage/test/debug/` (la ruta exacta puede variar según la versión de Android Gradle Plugin) y confirmar cobertura de los paquetes de lógica requeridos por la pauta.
