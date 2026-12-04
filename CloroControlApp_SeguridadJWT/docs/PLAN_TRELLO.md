# Plan de trabajo colaborativo — CloroControl

**Tablero sugerido:** `CloroControl | DSY1105 | Correcciones Nota 3`  
**Listas:** `Backlog` → `Por hacer` → `En progreso` → `En revisión` → `Hecho`.

> Los responsables `Integrante A` e `Integrante B` son marcadores porque los nombres no venían en el ZIP. Reemplazarlos por los nombres reales antes de crear tarjetas o entregar evidencias. La distribución debe reflejar el trabajo que efectivamente realice cada persona.

## Cómo crear el tablero real

1. Inicien sesión en Trello y creen un tablero con el nombre indicado.
2. Creen las cinco listas indicadas arriba.
3. Usen `docs/TABLERO_TRELLO.csv` para crear las tarjetas. Cada tarjeta debe incluir descripción, responsable, checklist de aceptación y enlace a la evidencia/commit.
4. Inviten a ambos integrantes y al docente si corresponde.
5. Muevan las tarjetas de lista solo cuando el trabajo y su evidencia estén comprobados.

El CSV y este plan dejan preparado el contenido del tablero, pero no representan un tablero Trello publicado. Hace falta crear el tablero desde una cuenta del equipo.

## Tarjetas y reparto propuesto

| ID | Tarjeta | Responsable | Lista inicial | Criterio de terminado |
|---|---|---|---|---|
| T01 | Revisar validaciones centralizadas | Integrante A | En revisión | Verificar `FormValidators` para correo, clave, granja, galpón, punto, ubicación, descripción y ppm; pruebas unitarias ejecutadas. |
| T02 | Probar transiciones entre pantallas | Integrante B | En revisión | Navegar por todas las rutas y comprobar que las transiciones de entrada/salida son fluidas. |
| T03 | Probar captura GPS/red de ubicación | Integrante A | Por hacer | Conceder permiso, obtener coordenadas, registrar una medición y verificar el texto guardado; probar también denegación. |
| T04 | Probar notificaciones de alertas | Integrante B | Por hacer | En Android 13+ conceder permiso; guardar una lectura de advertencia/crítica y comprobar título, severidad, granja y punto en la notificación. |
| T05 | Validar permisos y manifiesto | Integrante A | Por hacer | Confirmar permisos de ubicación y notificaciones; denegación no debe bloquear el registro manual. |
| T06 | Ejecutar pruebas Android completas | Integrante A + B | Por hacer | Gradle Sync, `testDebugUnitTest`, `assembleDebug` y recorrido manual sin errores. |
| T07 | Probar cámara y galería | Integrante B | Por hacer | Capturar/elegir imagen, verla en pantalla y verificar almacenamiento privado. |
| T08 | Comprobar backend y sincronización | Integrante A | Por hacer | Iniciar XAMPP y los tres microservicios Spring Boot (8081–8083), probar `/api/health`, guardar offline y sincronizar al recuperar red. |
| T09 | Revisar interfaz, roles e historial | Integrante B | Por hacer | Comprobar acceso por rol, filtros e interfaz en pantalla compacta. |
| T10 | Prueba integral y evidencias | Integrante A + B | Por hacer | Completar `docs/PRUEBAS_MANUALES.md`, guardar capturas/video y registrar defectos. |
| T11 | Publicar repositorio y dar acceso | Integrante A | Por hacer | Crear repo GitHub remoto, subir código, invitar al segundo integrante y al docente según las instrucciones. |
| T12 | Mantener contribuciones y revisión | Integrante B | Por hacer | Crear rama propia, commits reales y pull request revisado por el compañero. |
| T13 | Preparar defensa y entrega | Integrante A + B | Por hacer | Ambos pueden explicar validadores, navegación, GPS, notificaciones, offline-first y su contribución. |

## Reglas de colaboración

- Cada integrante configura su identidad Git real (`user.name` y `user.email`) y realiza sus propios commits.
- Trabajen en ramas diferentes, por ejemplo `feature/validaciones` y `feature/gps-notificaciones`.
- Integren cambios mediante Pull Request o revisión mutua; eviten que una sola persona haga todos los commits.
- No inventen fechas, capturas, tarjetas terminadas ni participación.
- Guarden evidencias del tablero y del historial de commits antes de la entrega.

## Comandos iniciales para vincular el repositorio local con GitHub

Después de crear un repositorio vacío en GitHub, desde la carpeta `CloroControlApp`:

```bash
git remote add origin https://github.com/USUARIO/CloroControlApp.git
git status
git add .
git commit -m "chore: preparar proyecto CloroControl para Nota 3"
git push -u origin main
```

Reemplacen `USUARIO` por la cuenta real. Antes de confirmar el primer commit, cada persona debe revisar el contenido y configurar su identidad. El repositorio local de este paquete está inicializado, pero no incluye remoto ni commits atribuidos a integrantes.
