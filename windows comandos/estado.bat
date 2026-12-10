
@echo off
setlocal
title Sonido Vivo - Estado del sistema
cd /d "%~dp0"

echo.
echo ==========================================
echo        ESTADO DE SONIDO VIVO
echo ==========================================
echo.

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta funcionando.
    pause
    exit /b 1
)

echo --- CONTENEDORES ---
docker compose ps

echo.
echo --- MYSQL ---
docker compose exec -T mysql-db sh -c "mysqladmin ping -h localhost -uroot -p\"$MYSQL_ROOT_PASSWORD\""
if errorlevel 1 echo [AVISO] MySQL no responde correctamente.

echo.
echo --- BACKEND ---
powershell -NoProfile -Command "try { $r = Invoke-WebRequest 'http://localhost:8080/swagger-ui/index.html' -UseBasicParsing -TimeoutSec 5; Write-Host ('HTTP ' + $r.StatusCode) } catch { Write-Host 'Backend no disponible' }"

echo.
echo Swagger: http://localhost:8080/swagger-ui/index.html
echo API: http://localhost:8080
echo.
pause
