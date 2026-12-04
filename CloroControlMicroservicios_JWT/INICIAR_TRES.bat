@echo off
setlocal
set "ROOT=%~dp0"
echo Iniciando los tres microservicios CloroControl...
start "CloroControl - Measurements (8081)" cmd /k "cd /d ""%ROOT%measurement-service"" ^&^& mvn spring-boot:run"
start "CloroControl - Corrective Actions (8082)" cmd /k "cd /d ""%ROOT%corrective-action-service"" ^&^& mvn spring-boot:run"
start "CloroControl - Users (8083)" cmd /k "cd /d ""%ROOT%user-service"" ^&^& mvn spring-boot:run"
echo.
echo Measurement Service:       http://localhost:8081/api/health
echo Corrective Action Service: http://localhost:8082/api/health
echo User Service:              http://localhost:8083/api/health
echo.
echo Se abrieron tres consolas independientes. Espera a que cada una indique Started.
pause
