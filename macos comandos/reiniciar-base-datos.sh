#!/usr/bin/env bash

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
cd "$PROJECT_ROOT"

printf '\n==========================================\n'
printf '      REINICIALIZAR BASE DE DATOS\n'
printf '==========================================\n\n'
printf 'ATENCIÓN: se eliminarán todos los datos de MySQL.\n'
printf 'Las tablas y registros se volverán a crear desde database/creacion-tablas.sql.\n\n'

read -r -p "Escribe RECREAR para continuar: " CONFIRMACION
if [[ "$CONFIRMACION" != "RECREAR" ]]; then
    printf '\nOperación cancelada.\n'
    exit 0
fi

if ! command -v docker >/dev/null 2>&1 || ! docker info >/dev/null 2>&1; then
    printf '[ERROR] Docker Desktop no está iniciado.\n' >&2
    exit 1
fi

if [[ ! -f .env ]]; then
    if [[ ! -f .env.example ]]; then
        printf '[ERROR] No existe .env.example.\n' >&2
        exit 1
    fi
    cp .env.example .env
    chmod 600 .env
    printf '[OK] Se creó .env desde .env.example.\n'
fi

if ! docker compose config --quiet; then
    printf '[ERROR] Hay un problema en docker-compose.yml o .env.\n' >&2
    exit 1
fi

printf '\nDeteniendo servicios...\n'
if ! docker compose down; then
    printf '[ERROR] No se pudieron detener los servicios.\n' >&2
    exit 1
fi

printf '\nEliminando volumen backend_mysql_data...\n'
if docker volume inspect backend_mysql_data >/dev/null 2>&1; then
    if ! docker volume rm backend_mysql_data; then
        printf '[ERROR] No se pudo eliminar el volumen backend_mysql_data.\n' >&2
        printf 'Comprueba si otro contenedor lo está utilizando.\n' >&2
        exit 1
    fi
    printf '[OK] Volumen eliminado.\n'
else
    printf '[AVISO] El volumen backend_mysql_data no existe; se creará al iniciar.\n'
fi

printf '\nCreando una base de datos nueva...\n'
exec "$SCRIPT_DIR/iniciar.sh"
