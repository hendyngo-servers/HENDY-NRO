#!/usr/bin/env python3
"""Prepare an isolated runtime data directory with local MySQL credentials.

The tracked project files are never modified. The game server uses relative
paths, so this script copies the data tree and patches only the temporary copy.
"""
from __future__ import annotations
import argparse
import os
import re
import shutil
from pathlib import Path

def java_value(value: str) -> str:
    if "\n" in value or "\r" in value:
        raise ValueError("Database configuration values cannot contain newlines")
    return value.replace("\\", "\\\\")

def set_property(path: Path, key: str, value: str) -> None:
    text = path.read_text(encoding="utf-8")
    pattern = re.compile(rf"(?mi)^({re.escape(key)}\s*=).*$")
    text, count = pattern.subn(lambda m: m.group(1) + java_value(value), text)
    if count != 1:
        raise ValueError(f"Expected exactly one {key} entry in {path}, found {count}")
    path.write_text(text, encoding="utf-8", newline="")

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", required=True, help="Temporary runtime root")
    args = parser.parse_args()
    password = os.environ.get("HENDY_DB_PASSWORD")
    if password is None or not password:
        raise SystemExit("Set HENDY_DB_PASSWORD before starting the server.")
    root = Path(__file__).resolve().parents[1]
    runtime = Path(args.output).resolve()
    if runtime.exists():
        shutil.rmtree(runtime)
    runtime.mkdir(parents=True)
    shutil.copytree(root / "data", runtime / "data")

    host = os.environ.get("HENDY_DB_HOST", "127.0.0.1")
    port = os.environ.get("HENDY_DB_PORT", "3306")
    database = os.environ.get("HENDY_DB_NAME", "hendy")
    user = os.environ.get("HENDY_DB_USER", "hendy_app")

    legacy = runtime / "data/girlkun/girlkun.properties"
    for key, value in (
        ("database.host", host), ("database.port", port),
        ("database.name", database), ("database.user", user),
        ("database.pass", password),
    ):
        set_property(legacy, key, value)

    secondary = runtime / "data/config/server.properties"
    for key, value in (
        ("db.url", f"jdbc:mysql://{host}:{port}/{database}?useSSL=false&serverTimezone=UTC&characterEncoding=utf8mb4"),
        ("db.user", user), ("db.password", password),
    ):
        set_property(secondary, key, value)

    print(f"Prepared isolated runtime data at {runtime}")
    print("Database credentials were applied only to the temporary runtime copy.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
