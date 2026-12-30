#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
: "${HENDY_DB_PASSWORD:?Set HENDY_DB_PASSWORD before starting HENDY-NRO}"
cd "$ROOT"
mvn -B -ntp package
RUNTIME_DIR="$(mktemp -d "${TMPDIR:-/tmp}/hendy-nro-runtime.XXXXXX")"
cleanup() { rm -rf "$RUNTIME_DIR"; }
trap cleanup EXIT INT TERM
python3 scripts/prepare-runtime.py --output "$RUNTIME_DIR"
CP="$ROOT/target/classes:$ROOT/legacy/Arriety_HENDY.jar:$ROOT/target/dependency/*:$ROOT/lib/*"
cd "$RUNTIME_DIR"
java -server -Xms512M -Xmx2048M -Dfile.encoding=UTF-8 -cp "$CP" com.girlkun.server.ServerManager
