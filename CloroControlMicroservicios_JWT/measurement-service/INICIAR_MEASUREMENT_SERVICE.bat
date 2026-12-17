@echo off
        title CloroControl Measurement Service
        cd /d "%~dp0"
        echo Iniciando CloroControl Measurement Service en el puerto 8081...
        mvn spring-boot:run
        pause
