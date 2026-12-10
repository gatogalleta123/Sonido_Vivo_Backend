#!/usr/bin/env bash

set -uo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
cd "$PROJECT_ROOT"

printf '\n==========================================\n'
printf '        ESTADO DE SONIDO VIVO\n'
printf '==========================================\n\n'

if ! command -v docker >/dev/null 2>&1 || ! docker info >/dev/null 2>&1; then
    printf '[ERROR] Docker Desktop no está funcionando.\n'
    exit 1
fi

printf '%s\n' '--- CONTENEDORES ---'
docker compose ps

printf '\n%s\n' '--- MYSQL ---'
if docker compose exec -T mysql-db sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqladmin ping -h localhost -uroot'; then
    printf '[OK] MySQL responde correctamente.\n'
else
    printf '[AVISO] MySQL no responde correctamente.\n'
fi

printf '\n%s\n' '--- BACKEND ---'
if HTTP_CODE="$(curl --silent --show-error --output /dev/null --write-out '%{http_code}' --max-time 5 \
    http://localhost:8080/swagger-ui/index.html 2>/dev/null)"; then
    printf 'Backend disponible: HTTP %s\n' "$HTTP_CODE"
else
    printf '[AVISO] Backend no disponible.\n'
fi

printf '\nSwagger: http://localhost:8080/swagger-ui/index.html\n'
printf 'API: http://localhost:8080\n\n'
