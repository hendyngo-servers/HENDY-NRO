# NROHENDY 1.0.2 — Java MMORPG server

HENDY-NRO/Girlkun-derived server renamed at the application/build identity level to **NROHENDY**. Existing Java package names `com.girlkun.*` and entry point `com.girlkun.server.ServerManager` are retained so internal references are not broken.

## Build in NetBeans / Ant

Requirements: full JDK 17 or 21, Apache Ant 1.10+.

```powershell
ant clean jar
ant test
```

The prepared build package includes eight user-supplied libraries under `lib/`. The public Git branch carries dependency metadata, but binary libraries are held out until redistribution rights are confirmed. See `lib/DEPENDENCIES.md`.

Build validation on OpenJDK 21.0.12 / Ant 1.10.15:
- 367 active Java source files compiled (12 stale event/map files are excluded and preserved under `optional-source`).
- `dist/NROHENDY.jar` produced successfully.
- `ant test`: 740 offline integrity checks passed.
- `ant compile-db-test`: optional MySQL smoke-test class compiled.

## Configure MySQL staging

The `girlkundb-1.0.0.jar` reads `data/config/girlkundb.properties`; it does not use the old `database.*` keys in `girlkun.properties` or the separate `db.*` sample. Create a local credential file using hidden password input:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\setup-db-config.ps1
ant db-test
```

`ant db-test` runs `SELECT 1` through the bundled GirlkunDB pool. It was not run against a live database during this build because no staging credentials/server were supplied. Do not use production credentials.

`Hendy.sql` is a 51-table development schema/seed snapshot for `hendy`, not a production migration. Back up before importing. The legacy game authentication still compares the provided password directly to the database value; coordinate password-hash migration across website/register/admin/game login before any public launch.

## Restore map and image resources

The package retains three original archives under `data/girlkun/recovered-archives/`. With 7-Zip installed, run:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\extract-game-assets.ps1
```

The supplied `map1.rar` has 161 tile-map binary files while the current manifest names 187 map IDs. 27 IDs remain missing, listed in `GAMEPLAYOPEN-INTEGRATION.md`. No fake map data is generated. The server's all-map startup and transitions still need runtime tests after the correct remaining files are recovered.

## Start

After adding local MySQL config and restoring the required map data:

```powershell
.\run.ps1 -Rebuild
```

Or double-click `run.bat`. `.un.ps1 -RunTests` runs offline tests; `.un.ps1 -TestDatabase` tests a reachable staging database.

## Scope and limits

Verified: Java compile and JAR packaging, offline integrity tests and compilation of the optional DB smoke test.

Not verified: actual server boot through all initialization, successful MySQL connection/login, player login, character selection, TCP client handshake, map entry, combat/EXP/drop, inventory save/recovery or production operation.

The supplied `gameplayopen.zip` has a 2022 MEDUSA/Girlkun Git history with 216 old Java source files. Most duplicate fully qualified classes already in the newer HENDY source, so importing all of them would create class conflicts. The original Unity/C# client project was not found in the supplied archive. Read `GAMEPLAYOPEN-INTEGRATION.md` for the source comparison and map coverage.

Do not merge or deploy this work until the staging integration gates pass.
