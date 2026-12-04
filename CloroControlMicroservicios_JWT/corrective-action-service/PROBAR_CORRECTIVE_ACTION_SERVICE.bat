@echo off
        title Ejecutar pruebas Maven
        cd /d "%~dp0"
        mvn clean test
        pause
