# Checklist de Evaluaciones Parciales 4 y 5 — DSY1105

Este documento es una guía de evidencias, no una declaración automática de cumplimiento. Marcar cada criterio solo después de probarlo y guardar evidencia.

## Evaluación Parcial 4 — Entrega grupal (6%)

| Indicador | Ponderación | Evidencia a preparar | Estado actual |
|---|---:|---|---|
| IE 3.1.1 App completa con pantallas, formularios y navegación | 15% | Recorrido de todas las pantallas y validaciones | Implementado; falta prueba final en equipo |
| IE 3.1.2 Microservicios Spring Boot con base de datos y endpoints | 15% | Tres proyectos independientes, esquemas MariaDB y CRUD | Backend entregado; falta prueba integral de todos los endpoints |
| IE 3.1.3 Integración app y microservicios con CRUD | 15% | Demostrar altas, consultas, actualizaciones y eliminaciones requeridas | Retrofit integrado en fuente; falta validar en Android |
| IE 3.1.4 API externa por Retrofit | 15% | Pantalla API externa con JSONPlaceholder | Implementada en fuente; falta validación en emulador |
| IE 3.2.1 Pruebas unitarias con cobertura mínima 80% | 15% | Reporte de cobertura real y pruebas que pasen | Pendiente ampliar y medir cobertura |
| IE 3.3.1 APK firmado y configuración técnica | 10% | APK release, `.jks`, configuración y README | Pendiente |
| IE 3.3.2 GitHub y Trello con colaboración real | 15% | Commits auténticos por integrante, tablero y tareas | Requiere acciones reales del equipo |

## Evaluación Parcial 5 — Defensa individual (24%)

| Indicador | Ponderación | Evidencia a practicar |
|---|---:|---|
| IE 3.1.1 Demuestra app e interacción con microservicios | 12% | Ejecutar la aplicación y flujos completos |
| IE 3.1.2 Explica estructura, lógica, entidades, endpoints y persistencia | 12% | Explicar los tres servicios y sus decisiones técnicas |
| IE 3.1.3 Modifica o ajusta funcionalidad en vivo con efecto en app/BD/backend | 40% | Practicar cambio real y comprobarlo en base de datos |
| IE 3.2.1 Ejecuta una prueba unitaria | 12% | Ejecutar prueba, explicar propósito y resultado |
| IE 3.2.2 Explica cómo testing mejora seguridad, estabilidad y confiabilidad | 8% | Explicar mocks, casos exitosos y errores |
| IE 3.3.1 Explica generación y firma del APK | 8% | Mostrar keystore, signing config y APK firmado |
| IE 3.3.2 Demuestra participación en GitHub y Trello | 8% | Mostrar commits, ramas y tareas propias |

## Nota de seguridad

El frontend envía JWT a los tres servicios, pero los controladores de Measurement Service y Corrective Action Service aún deben validar el token en servidor y aplicar autorización por rol/granja. Este punto debe resolverse antes de afirmar seguridad completa.

## Entrega colaborativa

La pauta exige evidencia real de GitHub, Trello y contribución individual. No fabricar commits, asignaciones ni capturas. Verificar los plazos y las condiciones de AVA del documento oficial.
