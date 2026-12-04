@echo off
setlocal
cd /d "%~dp0"
echo Ejecutando pruebas del User Service...
mvn clean test
pause
