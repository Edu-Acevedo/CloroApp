@echo off
setlocal
set "ROOT=%~dp0"
echo Abriendo los dos microservicios Spring Boot...
start "CloroControl - Measurements (8081)" cmd /k "cd /d ""%ROOT%measurement-service"" ^&^& mvn spring-boot:run"
start "CloroControl - Actions (8082)" cmd /k "cd /d ""%ROOT%corrective-action-service"" ^&^& mvn spring-boot:run"
echo.
echo Measurement Service: http://localhost:8081/api/health
echo Corrective Action Service: http://localhost:8082/api/health
echo Se abrieron dos consolas independientes.
pause
