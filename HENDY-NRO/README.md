# HENDY-NRO — Java MMORPG server

HENDY-NRO is the Java game-server repository. It is not the player-facing Unity/PC/Android/iOS client.

## Build and test

Requirements: JDK 17, Maven 3.9+, Apache Ant 1.10+, and MySQL 8/MariaDB 10.6+ for database integration tests.

```powershell
mvn -B -ntp clean package
ant clean jar
ant test
```

Maven resolves pinned public dependencies from Maven Central. The retained `legacy/Arriety_HENDY.jar` provides the compatibility runtime used by the original Girlkun source. The CI workflow compiles the full source tree and imports `Hendy.sql` into a disposable MariaDB service to verify JDBC connectivity, the 22 critical schema tables, and the `split_str` function.

## Configure and start

See [docs/STAGING-SETUP.md](docs/STAGING-SETUP.md). Use the launch scripts so the database password is injected into a temporary copy of the data directory, not committed to Git.

Windows:
```powershell
$env:HENDY_DB_USER = "root"
$env:HENDY_DB_PASSWORD = "<staging-password>"
.\scripts\run-server.ps1
```

Linux/macOS:
```bash
export HENDY_DB_USER=root HENDY_DB_PASSWORD='<staging-password>'
./scripts/run-server.sh
```

## Important remaining game-data gate

The repository currently has map JSON manifests but is missing the original binary `tile_set_info` and per-map `tile_map_data` files. The server now reports these missing resources clearly and refuses to initialize an invalid world. Restore the matching original HENDY/Girlkun game-data package before expecting the game world to load.

A successful Java compile or MySQL preflight is not proof of gameplay. Final acceptance still requires a compatible client to log in, select a character, enter World, move, fight, receive EXP/drop, and pass save/restart tests.

## Safety

- `Hendy.sql` is an empty-account staging bootstrap with static game templates, not a production migration.
- Normal startup no longer resets all account login timestamps or deletes transaction history. Those legacy operations require explicit environment opt-in.
- Database passwords are not stored in the tracked configuration.
- Do not merge this work to `main` or deploy production until the complete asset pack, staging DB, client handshake, and gameplay tests pass.
