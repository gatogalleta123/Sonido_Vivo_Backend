
@echo off
setlocal
title Sonido Vivo - Detener servicios
cd /d "%~dp0"

echo.
echo ==========================================
echo       DETENIENDO SONIDO VIVO
echo ==========================================
echo.

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta disponible.
    pause
    exit /b 1
)

docker compose down

if errorlevel 1 (
    echo [ERROR] No se pudieron detener los servicios.
    pause
    exit /b 1
)

echo.
echo [OK] Servicios detenidos.
echo [OK] Los datos de MySQL se conservaron.
echo.
pause
