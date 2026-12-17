# Pruebas Android y medición de cobertura — CloroControl

## Objetivo

Esta suite sigue la estrategia de la Guía 16 del profesor:

- **Modelo y reglas de negocio:** JUnit 5 + aserciones Kotest.
- **Repository:** JUnit 5 + MockK para simular servicios Retrofit y dependencias.
- **ViewModel:** JUnit 5 + MockK + `kotlinx-coroutines-test` para controlar corrutinas y estados.
- **Persistencia Room y DataStore:** pruebas JVM con Robolectric y bases de datos/almacenamiento de prueba.
- **Compose UI:** pruebas instrumentadas con JUnit 4 y `createComposeRule()`, como indica la guía para Compose UI Test.

## Pruebas incluidas

La suite contiene **83 pruebas unitarias** en `app/src/test` y **2 pruebas instrumentadas** en `app/src/androidTest` (85 en total). Incluye:

- `ChlorineRulesTest`, `FormValidatorsTest`, `UserSessionTest` y `PointsForFarmTest`.
- `AuthRepositoryTest`, `RemoteSyncRepositoryTest`, `ExternalPostsRepositoryTest` y `ChlorineRepositoryTest`.
- `BearerTokenInterceptorTest` y `ExternalApiRetrofitTest`.
- `AuthViewModelTest`, `MeasurementFormViewModelTest`, `ActionFormViewModelTest`, `ExternalPostsViewModelTest` y `MonitoringViewModelTest`.
- `SessionStoreTest` para persistencia de sesión/JWT.
- `ExternalPostsScreenTest` para visualización y reintento en Compose.

## Dependencias de testing

Se añadieron JUnit 6 con el plugin `de.mannodermaus.android-junit`, Kotest, MockK, `kotlinx-coroutines-test`, MockWebServer y Robolectric. Se mantiene JUnit 4 para las pruebas instrumentadas Compose y para el runner Robolectric mediante JUnit Vintage.

## Cómo ejecutar en Android Studio

1. Abre el proyecto `CloroControlApp`.
2. Espera a que termine Gradle Sync.
3. Abre la ventana **Gradle** (View → Tool Windows → Gradle).
4. En `CloroControlApp → app → Tasks → verification`, ejecuta `testDebugUnitTest`.
5. Comprueba que todas las pruebas unitarias terminen en `BUILD SUCCESSFUL`.
6. Para Compose UI, inicia un emulador Android y ejecuta `connectedDebugAndroidTest` desde las tareas de verificación.

También puedes hacer clic derecho sobre una clase de prueba y seleccionar **Run** para ejecutarla individualmente.

## Cómo medir el 80% solicitado

La cobertura está habilitada en el tipo de compilación `debug` mediante:

```kotlin
buildTypes {
    getByName("debug") {
        enableUnitTestCoverage = true
        enableAndroidTestCoverage = true
    }
}
```

Primero deben pasar las pruebas. Después ejecuta:

- `:app:createDebugUnitTestCoverageReport`
- `:app:createDebugAndroidTestCoverageReport` (con emulador conectado)

Android Gradle Plugin genera los informes HTML en:

- `app/build/reports/coverage/test/debug/index.html`
- `app/build/reports/coverage/androidTest/debug/connected/index.html`

Revisa el porcentaje de **líneas y ramas** en las clases de lógica (`domain`, `data/repository`, `data/preferences` y `ui/viewmodel`). La rúbrica solicita al menos 80% de cobertura de la lógica. No se debe declarar que se alcanzó el 80% hasta comprobarlo en el informe generado en el equipo. Si el informe queda bajo 80%, abre las clases/paquetes con líneas rojas y agrega pruebas para esas ramas; vuelve a ejecutar todos los tests y el informe.

> Nota: la cobertura no se genera si fallan las pruebas asociadas. Android recomienda habilitar ambas propiedades de cobertura y ejecutar las tareas de informe del tipo de test correspondiente.

## Limitaciones de validación de esta entrega

El código de pruebas y la configuración se prepararon para la versión actual del proyecto. El entorno donde se preparó el ZIP no tiene Android SDK ni Android Gradle instalado, por lo que **la compilación y la cifra real de cobertura deben confirmarse en Android Studio**. No se presenta el 80% como un resultado ya medido.
