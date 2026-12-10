#!/usr/bin/env bash

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
cd "$PROJECT_ROOT"

pausar() {
    if [[ -t 0 ]]; then
        read -r -p "Presiona Enter para cerrar..." _
    fi
}

fallar() {
    printf '\n[ERROR] %s\n' "$1"
    pausar
    exit 1
}

abrir_terminal_logs_backend() {
    if ! command -v osascript >/dev/null 2>&1; then
        printf '[AVISO] No se encontró osascript. Puedes ver los logs con: docker compose logs -f backend-api\n'
        return
    fi

    if ! osascript - "$PROJECT_ROOT" <<'APPLESCRIPT'
on run argv
    set projectPath to item 1 of argv
    set shellCommand to "cd " & quoted form of projectPath & " && docker compose logs --follow backend-api"
    tell application "Terminal"
        do script shellCommand
        activate
    end tell
end run
APPLESCRIPT
    then
        printf '[AVISO] No se pudo abrir Terminal automáticamente. Puedes ver los logs con: docker compose logs -f backend-api\n'
    fi
}

printf '\n==========================================\n'
printf '       SONIDO VIVO - INICIAR SISTEMA\n'
printf '==========================================\n\n'

if ! command -v docker >/dev/null 2>&1; then
    fallar "Docker no está instalado o no está disponible en PATH."
fi

printf '[1/6] Comprobando Docker...\n'
if ! docker info >/dev/null 2>&1; then
    fallar "Docker Desktop no está iniciado. Ábrelo, espera a que arranque e inténtalo otra vez."
fi
printf '[OK] Docker está funcionando.\n'

printf '\n[2/6] Comprobando variables de entorno...\n'
if [[ ! -f .env ]]; then
    if [[ ! -f .env.example ]]; then
        fallar "No existe .env.example en la raíz del proyecto."
    fi
    if ! cp .env.example .env; then
        fallar "No se pudo crear .env desde .env.example."
    fi
    chmod 600 .env || fallar "No se pudieron proteger los permisos del archivo .env."
    printf '[OK] Se creó .env desde .env.example.\n'
else
    printf '[OK] Se encontró .env. No se modificará.\n'
fi

MYSQL_PASSWORD="$(awk -F= '$1 == "MYSQL_ROOT_PASSWORD" { print substr($0, index($0, "=") + 1); exit }' .env | tr -d '\r')"
JWT_SECRET="$(awk -F= '$1 == "JWT_SECRET" { print substr($0, index($0, "=") + 1); exit }' .env | tr -d '\r')"
JWT_SECRET="${JWT_SECRET#\"}"
JWT_SECRET="${JWT_SECRET%\"}"
JWT_SECRET="${JWT_SECRET#\'}"
JWT_SECRET="${JWT_SECRET%\'}"

if [[ -z "$MYSQL_PASSWORD" ]]; then
    fallar "MYSQL_ROOT_PASSWORD está vacío en .env."
fi
if [[ "${#JWT_SECRET}" -lt 32 ]]; then
    fallar "JWT_SECRET debe tener al menos 32 caracteres. Actualiza .env; el archivo .env.example no reemplaza un .env existente."
fi

MYSQL_CONTAINER="$(docker compose ps -q mysql-db)"
if [[ -z "$MYSQL_CONTAINER" ]]; then
    printf '\n[3/6] Comprobando el puerto 3306...\n'
    if command -v lsof >/dev/null 2>&1; then
        PROCESO_PUERTO="$(lsof -nP -iTCP:3306 -sTCP:LISTEN 2>/dev/null || true)"
        if [[ -n "$PROCESO_PUERTO" ]]; then
            printf '%s\n' "$PROCESO_PUERTO"
            printf 'Detén el MySQL local (por ejemplo, con "brew services stop mysql") y vuelve a ejecutar el script.\n'
            fallar "El puerto 3306 está ocupado y Docker no puede publicar MySQL."
        fi
    fi
    printf '[OK] Puerto 3306 disponible.\n'
else
    printf '[3/6] Ya existe un contenedor MySQL del proyecto.\n'
fi

printf '\n[4/6] Validando Docker Compose...\n'
if ! docker compose config --quiet; then
    fallar "Hay un problema en docker-compose.yml o en las variables de .env."
fi
printf '[OK] Configuración válida.\n'

printf '\n[5/6] Construyendo e iniciando MySQL y backend...\n'
if ! docker compose up --build -d; then
    printf '\nÚltimos registros de Docker Compose:\n'
    docker compose logs --tail=80 || true
    fallar "No se pudieron iniciar los servicios."
fi

printf '\nAbriendo otra terminal para mostrar los registros del backend...\n'
abrir_terminal_logs_backend

printf '\nEsperando a que MySQL esté preparado...\n'
MYSQL_CONTAINER="$(docker compose ps -q mysql-db)"
if [[ -z "$MYSQL_CONTAINER" ]]; then
    docker compose logs --tail=80 mysql-db || true
    fallar "No se encontró el contenedor MySQL."
fi

MYSQL_LISTO=false
for ((intento = 1; intento <= 60; intento++)); do
    ESTADO_MYSQL="$(docker inspect --format '{{.State.Health.Status}}' "$MYSQL_CONTAINER" 2>/dev/null || true)"
    if [[ "$ESTADO_MYSQL" == "healthy" ]]; then
        MYSQL_LISTO=true
        break
    fi
    if [[ "$ESTADO_MYSQL" == "unhealthy" ]]; then
        break
    fi
    sleep 2
done

if [[ "$MYSQL_LISTO" != true ]]; then
    docker compose logs --tail=80 mysql-db || true
    fallar "MySQL no alcanzó el estado saludable. Revisa los registros anteriores."
fi
printf '[OK] MySQL está preparado.\n'

printf '\n[6/6] Esperando a que el backend responda...\n'
BACKEND_LISTO=false
for ((intento = 1; intento <= 60; intento++)); do
    if curl --silent --show-error --fail --output /dev/null --max-time 3 \
        http://localhost:8080/swagger-ui/index.html 2>/dev/null; then
        BACKEND_LISTO=true
        break
    fi
    sleep 2
done

if [[ "$BACKEND_LISTO" != true ]]; then
    docker compose logs --tail=100 backend-api || true
    fallar "El backend todavía no responde. Revisa los registros anteriores."
fi

printf '\n==========================================\n'
printf '       SONIDO VIVO ESTÁ FUNCIONANDO\n'
printf '==========================================\n'
printf 'MySQL:    localhost:3306\n'
printf 'Backend:  http://localhost:8080\n'
printf 'Swagger:  http://localhost:8080/swagger-ui/index.html\n'
printf 'Los contenedores continúan ejecutándose.\n\n'

if command -v open >/dev/null 2>&1; then
    open http://localhost:8080/swagger-ui/index.html || true
fi

pausar
