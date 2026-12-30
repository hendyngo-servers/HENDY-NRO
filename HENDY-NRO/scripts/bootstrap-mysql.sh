#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DB_HOST="${MYSQL_HOST:-127.0.0.1}"
DB_PORT="${MYSQL_PORT:-3306}"
DB_NAME="${MYSQL_DATABASE:-hendy}"
DB_USER="${MYSQL_USER:-root}"
cd "$ROOT"
command -v mysql >/dev/null || { echo "mysql client is required" >&2; exit 1; }
echo "Creating database $DB_NAME on $DB_HOST:$DB_PORT (password prompt follows)."
mysql --host="$DB_HOST" --port="$DB_PORT" --user="$DB_USER" --password \
  --execute="CREATE DATABASE IF NOT EXISTS `$DB_NAME` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo "Importing HENDY-NRO schema and static game templates."
mysql --host="$DB_HOST" --port="$DB_PORT" --user="$DB_USER" --password "$DB_NAME" < HENDY.sql
echo "Import complete. Run ant db-preflight or the DatabasePreflight Maven runner to verify."
