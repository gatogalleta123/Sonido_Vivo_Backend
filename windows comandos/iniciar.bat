
@echo off
setlocal EnableExtensions
title Sonido Vivo - Iniciar servicios
cd /d "%~dp0"

echo.
echo ==========================================
echo       SONIDO VIVO - INICIAR SISTEMA
echo ==========================================
echo.

REM Comprobar Docker instalado
where docker >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker no esta instalado o no esta en PATH.
    pause
    exit /b 1
)

REM Comprobar Docker Desktop / motor
echo [1/6] Comprobando Docker...
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker Desktop no esta iniciado.
    echo Abre Docker Desktop, espera a que arranque y vuelve a ejecutar.
    pause
    exit /b 1
)
echo [OK] Docker esta funcionando.

REM Crear .env si no existe
echo.
echo [2/6] Comprobando variables de entorno...

if not exist ".env" (
    if not exist ".env.example" (
        echo [ERROR] No existe .env.example.
        pause
        exit /b 1
    )
    copy /Y ".env.example" ".env" >nul
    if errorlevel 1 (
        echo [ERROR] No se pudo crear .env.
        pause
        exit /b 1
    )
    echo [OK] Archivo .env creado desde .env.example.
) else (
    echo [OK] Archivo .env existente. No se modificara.
)

REM Comprobar puerto 3306.
REM Si nuestro MySQL ya esta funcionando, no bloquearlo.
set "MYSQL_ID="
for /f "delims=" %%i in ('docker compose ps -q mysql-db 2^>nul') do set "MYSQL_ID=%%i"

if not defined MYSQL_ID (
    echo.
    echo [3/6] Comprobando puerto 3306...
    powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue) { exit 1 } else { exit 0 }"
    if errorlevel 1 (
        echo [ERROR] El puerto 3306 esta ocupado.
        echo Si MySQL de XAMPP esta activo, detenlo desde XAMPP.
        echo Despues vuelve a ejecutar este archivo.
        pause
        exit /b 1
    )
    echo [OK] Puerto 3306 disponible.
) else (
    echo [OK] Ya existe un contenedor MySQL del proyecto.
)

REM Validar configuracion Compose
echo.
echo [4/6] Validando Docker Compose...
docker compose config --quiet
if errorlevel 1 (
    echo [ERROR] Hay un problema en docker-compose.yml o .env.
    pause
    exit /b 1
)

REM Construir e iniciar servicios
echo.
echo [5/6] Construyendo e iniciando MySQL y backend...
docker compose up --build -d
if errorlevel 1 (
    echo [ERROR] No se pudieron iniciar los servicios.
    echo Ejecuta estado.bat y revisa los registros.
    pause
    exit /b 1
)

echo Abriendo otra terminal para mostrar los registros del backend...
start "Sonido Vivo - Registros backend" cmd /k "docker compose logs --follow backend-api"

REM Esperar a que MySQL este saludable
echo.
echo Esperando a que MySQL este preparado...

set "MYSQL_ID="
for /f "delims=" %%i in ('docker compose ps -q mysql-db') do set "MYSQL_ID=%%i"

if not defined MYSQL_ID (
    echo [ERROR] No se encontro el contenedor MySQL.
    pause
    exit /b 1
)

set /a INTENTOS=0

:ESPERAR_MYSQL
set /a INTENTOS+=1

for /f "delims=" %%h in ('docker inspect --format "{{.State.Health.Status}}" %MYSQL_ID% 2^>nul') do set "SALUD=%%h"

if /i "%SALUD%"=="healthy" goto MYSQL_LISTO

if %INTENTOS% GEQ 60 (
    echo [ERROR] MySQL no alcanzo el estado saludable.
    echo Revisa: docker compose logs mysql-db
    pause
    exit /b 1
)

timeout /t 2 /nobreak >nul
goto ESPERAR_MYSQL

:MYSQL_LISTO
echo [OK] MySQL esta preparado.
echo [OK] La inicializacion SQL se ejecuta automaticamente en volumenes nuevos.

REM Esperar a que el backend responda
echo.
echo [6/6] Esperando al backend...

set /a INTENTOS=0

:ESPERAR_BACKEND
set /a INTENTOS+=1

powershell -NoProfile -Command "try { $r = Invoke-WebRequest -Uri 'http://localhost:8080/swagger-ui/index.html' -UseBasicParsing -TimeoutSec 3; if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 400) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>&1

if not errorlevel 1 goto BACKEND_LISTO

if %INTENTOS% GEQ 60 (
    echo [AVISO] El backend todavia no responde.
    echo Consulta los registros con: docker compose logs backend-api
    pause
    exit /b 1
)

timeout /t 2 /nobreak >nul
goto ESPERAR_BACKEND

:BACKEND_LISTO
echo.
echo ==========================================
echo       SONIDO VIVO ESTA FUNCIONANDO
echo ==========================================
echo.
echo MySQL:    localhost:3306
echo Backend:  http://localhost:8080
echo Swagger:  http://localhost:8080/swagger-ui/index.html
echo.
echo Los contenedores continuan ejecutandose.
echo.

start "" "http://localhost:8080/swagger-ui/index.html"

pause
exit /b 0
