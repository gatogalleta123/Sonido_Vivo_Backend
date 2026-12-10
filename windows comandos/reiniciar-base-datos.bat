
@echo off
setlocal EnableExtensions
title Sonido Vivo - Reiniciar base de datos
cd /d "%~dp0"

echo.
echo ==========================================
echo      REINICIALIZAR BASE DE DATOS
echo ==========================================
echo.
echo ATENCION:
echo Se eliminaran todos los datos de MySQL.
echo Se volveran a crear las tablas y registros
echo utilizando database/creacion-tablas.sql.
echo.
echo El resto de archivos del proyecto no se modifica.
echo.

set "CONFIRMACION="
set /p "CONFIRMACION=Escribe RECREAR para continuar: "

if /i not "%CONFIRMACION%"=="RECREAR" (
    echo.
    echo Operacion cancelada.
    pause
    exit /b 0
)

echo.
echo Comprobando Docker...
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta iniciado.
    pause
    exit /b 1
)

if not exist ".env" (
    if not exist ".env.example" (
        echo [ERROR] No existe .env.example.
        pause
        exit /b 1
    )
    copy /Y ".env.example" ".env" >nul
)

echo.
echo Deteniendo servicios...
docker compose down
if errorlevel 1 (
    echo [ERROR] No se pudieron detener los servicios.
    pause
    exit /b 1
)

echo.
echo Eliminando volumen backend_mysql_data...
docker volume rm backend_mysql_data
if errorlevel 1 (
    echo [ERROR] No se pudo eliminar el volumen.
    echo Comprueba si algun otro contenedor lo esta utilizando.
    pause
    exit /b 1
)

echo.
echo [OK] Volumen eliminado.
echo.
echo Creando una base de datos nueva...

call "%~dp0iniciar.bat"
exit /b %errorlevel%
