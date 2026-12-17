@echo off
        title CloroControl Corrective Action Service
        cd /d "%~dp0"
        echo Iniciando CloroControl Corrective Action Service en el puerto 8082...
        mvn spring-boot:run
        pause
