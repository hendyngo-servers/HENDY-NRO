# HENDY-NRO staging setup and boot procedure

## Current state

The current repository snapshot is missing original binary map files:
- `data/girlkun/map/tile_set_info`
- `data/girlkun/map/tile_map_data/<map-id>` for every map in `map_manifest.json`
- `data/girlkun/map1/tile_map_data/<map-id>` for every map in its manifest

The JSON map manifests are metadata only. They cannot replace the original collision/tile data. The server now fails with a clear message when these files are missing instead of silently continuing with null maps. Do not create zero-filled or guessed map files for production.

## 1. Requirements

- JDK 17 (active source and retained runtime use Java 17 bytecode).
- Apache Maven 3.9+ or Apache Ant 1.10+.
- MySQL 8.0 or MariaDB 10.6+.
- Python 3.9+ for isolated runtime config preparation.
- `legacy/Arriety_HENDY.jar` is retained for Girlkun compatibility classes. Maven Central dependencies are pinned in `pom.xml`; no proprietary JAR is downloaded from an unknown mirror.

## 2. Build

From the `HENDY-NRO` directory:

```powershell
mvn -B -ntp clean package
```

Or with Ant and Maven available on PATH:

```powershell
ant clean jar
ant test
ant asset-preflight
```

Maven resolves public libraries and MySQL Connector/J into `target/dependency`. The Ant project uses the same directory and retained legacy JAR.

## 3. Prepare a disposable staging database

Create an empty database named `hendy`, then import `Hendy.sql`.

Windows PowerShell:
```powershell
$env:MYSQL_HOST = "127.0.0.1"
$env:MYSQL_PORT = "3306"
$env:MYSQL_DATABASE = "hendy"
$env:MYSQL_USER = "root"
.\scripts\bootstrap-mysql.ps1
```

Linux/macOS:
```bash
MYSQL_HOST=127.0.0.1 MYSQL_PORT=3306 MYSQL_DATABASE=hendy MYSQL_USER=root ./scripts/bootstrap-mysql.sh
```

The SQL is schema and static game-template data only. It contains no account/player seed records. It is a bootstrap for an empty staging database, not a production migration. Back up and inspect any existing database before importing.

The SQL defines `split_str(value, separator, position)`, used by legacy leaderboard queries.

## 4. Verify MySQL

```powershell
$env:HENDY_DB_URL = "jdbc:mysql://127.0.0.1:3306/hendy?useSSL=false&serverTimezone=UTC&characterEncoding=utf8mb4"
$env:HENDY_DB_USER = "root"
$env:HENDY_DB_PASSWORD = "<your-staging-password>"
mvn -Dexec.mainClass=DatabasePreflight -Dexec.classpathScope=test exec:java
```

The preflight checks JDBC connectivity, 22 required game tables, and `split_str`. It does not insert or alter account/player data.

## 5. Start with a temporary config copy

The legacy GirlkunDB layer reads `data/girlkun/girlkun.properties`. Launch scripts copy the data directory to a temporary runtime folder and apply the password there, so tracked source configuration is not modified.

Windows:
```powershell
$env:HENDY_DB_HOST = "127.0.0.1"
$env:HENDY_DB_PORT = "3306"
$env:HENDY_DB_NAME = "hendy"
$env:HENDY_DB_USER = "root"
$env:HENDY_DB_PASSWORD = "<your-staging-password>"
.\scripts\run-server.ps1
```

Linux/macOS:
```bash
export HENDY_DB_HOST=127.0.0.1 HENDY_DB_PORT=3306 HENDY_DB_NAME=hendy
export HENDY_DB_USER=root HENDY_DB_PASSWORD='<your-staging-password>'
./scripts/run-server.sh
```

The launcher does not reset account login timestamps or delete transaction history by default. Those destructive legacy operations require explicit opt-in flags.

## 6. Acceptance criteria

1. Maven compiles all Java sources on JDK 17.
2. SQL import completes.
3. Database preflight confirms the JDBC connection, required tables, and `split_str`.
4. Asset preflight confirms all original binary map resources exist.
5. Server log confirms the TCP listener is bound on the configured port.
6. A compatible client completes login, character selection, enters World, moves, attacks a mob, receives EXP/drop, and survives save/restart.

Steps 1–3 are build/database validation only. Step 4 is currently blocked by missing binary map assets in this repository snapshot. Steps 5–6 require the complete matching asset pack and an actual compatible client before the server can be called playable.

## 7. Original data still required

Restore the matching original HENDY/Girlkun game-data package, especially binary `tile_set_info` and per-map `tile_map_data` files. Verify all other binary resources against the client version. Preserve the original files; do not generate fake replacements.

The original proprietary Girlkun network/database libraries must remain traceable to an authorized source. The retained legacy JAR is used as a compatibility runtime; CI compilation must prove whether it supplies every required class. Do not substitute guessed libraries if it does not.
