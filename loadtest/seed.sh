#!/usr/bin/env bash
# Использование: ./loadtest/seed.sh [N]   (по умолчанию 1 000 000; N задаёт преподаватель)
set -euo pipefail
N="${1:-1000000}"
docker compose up -d db app
echo "Жду приложение (нужно, чтобы Hibernate создал таблицы)..."
until curl -sf -o /dev/null http://localhost:8080/; do sleep 1; done
docker compose exec -T db psql -U nfclick -d nfclick -v n="$N" < loadtest/seed.sql
echo "Загружено меток: $N"
