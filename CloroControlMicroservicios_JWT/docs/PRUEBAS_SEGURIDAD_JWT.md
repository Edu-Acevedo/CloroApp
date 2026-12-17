# Pruebas de seguridad JWT — CloroControl

## 1. Actualizar y ejecutar

1. Detener las tres aplicaciones Spring Boot.
2. Mantener XAMPP/MariaDB activo.
3. Ejecutar nuevamente User Service, Measurement Service y Corrective Action Service. Los tres deben usar el mismo `JWT_SECRET`.
4. Volver a iniciar sesión desde Android o enviar `POST http://localhost:8083/api/auth/login` con una cuenta demo. El nuevo token debe contener `role` y `assignedFarms`.

## 2. Obtener un token

`POST http://localhost:8083/api/auth/login`

```json
{
  "email": "operario@demo.cl",
  "password": "Demo123"
}
```

Copiar el campo `token`. En Postman, configurar Bearer Token o en PowerShell definir `$token = "..."`.

## 3. Verificar autenticación

- `GET http://localhost:8081/api/measurements` sin token: debe responder 401.
- `GET http://localhost:8082/api/actions` sin token: debe responder 401.
- `GET http://localhost:8081/api/health` sin token: debe responder 200.
- Repetir los GET de negocio con `Authorization: Bearer $token`: deben responder 200.

## 3.1. Probar desde PowerShell sin Postman

```powershell
$login = Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/auth/login" -ContentType "application/json" -Body '{"email":"operario@demo.cl","password":"Demo123"}'
$token = $login.token
$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/api/measurements" -Headers $headers
Invoke-RestMethod -Method Get -Uri "http://localhost:8082/api/actions" -Headers $headers
```

Para comprobar que el bloqueo funciona, repetir uno de esos GET sin `-Headers $headers`: debe responder HTTP 401. Luego iniciar sesión como `jefatura@demo.cl` y hacer un POST: debe responder HTTP 403.

Ejemplo de medición para el usuario operario autenticado:

```powershell
$measurement = @{ clientId="security-demo-001"; farm="Granja Norte"; shed="Galpón 1"; pointCode="P1"; location="Entrada"; chlorinePpm=3.5; measuredAt=[DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds(); status="NORMAL"; createdBy="operario@demo.cl" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/measurements" -Headers $headers -ContentType "application/json" -Body $measurement
```

Para un POST de acción correctiva, el JSON debe incluir `farm` y `responsible` debe coincidir con el correo autenticado.

### 3.2. Verificar el rol AUDITOR

Iniciar sesión con una cuenta de auditor. La primera cuenta tiene acceso de consulta a las tres granjas; las cuentas numeradas tienen las asignaciones indicadas en `DemoAccounts` de Android.

```powershell
$auditorLogin = Invoke-RestMethod -Method Post -Uri "http://localhost:8083/api/auth/login" -ContentType "application/json" -Body '{"email":"auditor@demo.cl","password":"Demo123"}'
$auditorHeaders = @{ Authorization = "Bearer $($auditorLogin.token)" }
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/api/measurements" -Headers $auditorHeaders
Invoke-RestMethod -Method Get -Uri "http://localhost:8082/api/actions" -Headers $auditorHeaders

$auditorMeasurement = @{ clientId="auditor-security-001"; farm="Granja Norte"; shed="Galpón 1"; pointCode="P1"; location="Entrada"; chlorinePpm=3.5; measuredAt=[DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds(); status="NORMAL"; createdBy="auditor@demo.cl" } | ConvertTo-Json
try {
    Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/measurements" -Headers $auditorHeaders -ContentType "application/json" -Body $auditorMeasurement
    Write-Error "FALLO: AUDITOR no debería poder registrar mediciones."
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 403) { Write-Host "OK: AUDITOR recibió HTTP 403 al intentar registrar." } else { throw }
}
```

Resultado esperado: ambos GET responden 200; el POST de medición responde 403. Las operaciones POST/PUT/DELETE de acciones también están bloqueadas para AUDITOR.

## 4. Matriz de roles

| Operación | OPERARIO | SUPERVISOR | JEFATURA | AUDITOR |
|---|---|---|---|---|
| Consultar registros de granjas asignadas | Sí | Sí | Sí, todas | Sí, asignadas |
| Registrar medición/acción en granja asignada | Sí | Sí | No (403) | No (403) |
| Registrar fuera de granjas asignadas | No (403) | No (403) | No escribe | No (403) |
| Modificar medición propia | Sí | Sí | No | No (403) |
| Modificar medición ajena dentro de su granja | No | Sí | No | No (403) |
| Modificar acción propia pendiente | Sí | Sí (solo validar) | No | No (403) |
| Validar acción | No (403) | Sí | No (403) | No (403) |
| Eliminar acción pendiente dentro de granja | Responsable | Sí | No | No (403) |

## 5. Campo `farm` en acciones

El JSON de `POST /api/actions` y `PUT /api/actions/{clientId}` debe incluir `farm`, con el nombre de una de las granjas que aparecen en `assignedFarms` del token. Por ejemplo: `"farm": "Granja Norte"`.

## 6. Respuestas esperadas

- `200` o `201`: operación correcta.
- `204`: DELETE correcto.
- `400`: JSON o datos inválidos.
- `401`: token ausente, inválido o expirado.
- `403`: rol/usuario/granja sin autorización.
- `404`: recurso inexistente.

## 7. Notas

Los tokens anteriores a esta actualización no contienen la claim `assignedFarms`; cerrar sesión e iniciar sesión otra vez para recibir uno nuevo. No compartir el JWT ni publicar `JWT_SECRET`.
