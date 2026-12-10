#!/usr/bin/env bash

set -Eeuo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"
cd "$PROJECT_ROOT"

if ! command -v docker >/dev/null 2>&1 || ! docker info >/dev/null 2>&1; then
    printf '[ERROR] Docker Desktop no está disponible.\n' >&2
    exit 1
fi

printf '\n==========================================\n'
printf '       DETENIENDO SONIDO VIVO\n'
printf '==========================================\n\n'

if ! docker compose down; then
    printf '[ERROR] No se pudieron detener los servicios.\n' >&2
    exit 1
fi

printf '\n[OK] Servicios detenidos.\n'
printf '[OK] Los datos de MySQL se conservaron.\n\n'
