# HENDY-NRO Online Game Server

Java 17 TCP game server structured for NetBeans (Ant `build.xml`) and IntelliJ IDEA (`CBRO.iml`), paired with a MySQL/MariaDB schema (`Hendy.sql`) and binary XOR packet protocol.

## Directory Layout

```text
HENDY-NRO/
├── Hendy.sql        # MySQL schema & seed data (accounts, players, maps, mobs, NPCs, items, skills, clans)
├── build/           # Compiled class staging directory
├── data/            # Server config and girlkun/ asset & template bundle (16 subdirs, girlkun.properties, menunpc.txt, reward.data)
├── dist/            # Packaged JAR output directory
├── lib/             # External JAR dependencies (MySQL Connector/J, HikariCP, Gson, Logback)
├── log/             # Runtime logs & audit trail
├── nbproject/       # NetBeans Ant metadata and build properties
├── out/             # IntelliJ IDEA compiled output directory
├── src/             # Java game server source code
├── test/            # Unit & protocol verification tests
├── .gitignore
├── build.xml        # Apache Ant build descriptor
├── CBRO.iml         # IntelliJ IDEA module descriptor
├── manifest.mf      # Executable JAR manifest
├── README.md
├── run.bat          # Windows Command Prompt launcher
└── run.ps1          # PowerShell launcher with JDK checks & memory tuning
```

## Quick Start

1. **Import database**: Create a MariaDB/MySQL database named `hendy` and import `Hendy.sql` (51 tables; note line 1 contains a stray `ngo` prefix before `-- phpMyAdmin SQL Dump` that should be removed before importing).
2. **Add libraries**: Place `mysql-connector-j`, `HikariCP`, `gson`, and `slf4j-simple` JARs inside `lib/` (see `lib/DEPENDENCIES.md`).
3. **Configure server**: Update server ID (`1` for `clan_sv1`, `2` for `clan_sv2`), host, port, and database settings in `data/girlkun/girlkun.properties` (loaded first when present; falls back to `data/config/server.properties`). See `data/girlkun/girlkun.txt` for the full `girlkun/` layout.
4. **Build JAR**:
   - Ant: `ant jar`
   - NetBeans: Open project and press `F11` (Clean and Build)
   - IntelliJ IDEA: Open `CBRO.iml` and build module
5. **Run server**:
   - Windows CMD: `run.bat`
   - PowerShell: `.\run.ps1 -MinMem 512M -MaxMem 2048M`
   - Ant: `ant run`

## Default Network Configuration

- **Game TCP Port**: `14445`
- **Database**: `jdbc:mysql://127.0.0.1:3306/hendy`
- **Encryption**: Rotating XOR session cipher initialized during handshake (`Cmd.GET_SESSION_ID = -27`)
- **Encoding**: UTF-8 binary streams via `java.io.DataInputStream` / `DataOutputStream`

## Running Unit Tests

```bash
ant test
```
