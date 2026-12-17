@echo off
setlocal
set "ROOT=%~dp0"
echo ===============================================
echo Pruebas unitarias de los tres microservicios
echo ===============================================
for %%S in (measurement-service corrective-action-service user-service) do (
  echo.
  echo Ejecutando pruebas de %%S ...
  pushd "%ROOT%%%S"
  call mvn clean test
  if errorlevel 1 (
    echo ERROR: Fallaron las pruebas de %%S.
    popd
    pause
    exit /b 1
  )
  popd
)
echo.
echo Todas las pruebas Maven terminaron correctamente.
pause
