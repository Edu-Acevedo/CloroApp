@echo off
setlocal
cd /d "%~dp0"
echo Iniciando CloroControl User Service en http://localhost:8083 ...
mvn spring-boot:run
pause
