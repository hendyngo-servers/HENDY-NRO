# HENDY-NRO 1.0.1 — Java Game Server

This repository contains the HENDY-NRO Java game-server source, the Girlkun game-data bundle, and the MySQL/MariaDB schema. The project is an evolution of the existing Girlkun/Medusa codebase; it is not a replacement game implementation.

## Repository layout

- `src/`: Java server source (380 `.java` files in the inspected snapshot).
- `data/girlkun/`: server-side data tables, map/item/mob templates, image-version indexes, text resources, and icon files.
- `data/config/server.properties`: secondary server configuration sample.
- `Hendy.sql`: schema and seed-data snapshot for the `hendy` database.
- `sql/compat/`: optional SQL compatibility routines referenced by the Java source.
- `lib/`: external JARs required by the original NetBeans project; see [lib/DEPENDENCIES.md](lib/DEPENDENCIES.md).
- `legacy/Arriety_HENDY.jar`: retained legacy binary; it is not a substitute for the missing source dependencies.
- `build.xml`, `nbproject/`: Apache Ant / NetBeans project configuration.
- `run.bat`, `run.ps1`: Windows launch scripts.

## Java and IDE compatibility

The project is configured to compile with Java language/bytecode level 17. This is the compatibility baseline intended to allow builds on JDK 17 and newer JDKs (including JDK 21 and later). It does **not** mean that every JDK/NetBeans combination has been independently built and certified. Use a full JDK, not a JRE, for compilation.

The NetBeans Ant project files are retained. Open the `HENDY-NRO` folder as an existing Ant project. The actual application entry point is `com.girlkun.server.ServerManager`.

## Required libraries — current blocker

The original NetBeans project references these JARs under `lib/`:

- `GirlkunNetwork.jar`
- `girlkundb-1.0.0.jar`
- `apache-commons-lang.jar`
- `json_simple-1.1.jar`
- `lombok.jar`
- `okhttp-3.0.0.jar`
- `okio-1.6.0.jar`

Those JAR files are not present in the current repository snapshot. The build now stops with an explicit missing-library message instead of reporting an ambiguous Java compilation failure. Restore the exact authorized dependencies into `lib/` before running `ant jar`. Do not treat the legacy executable JAR as a drop-in replacement for the dependency set.

## Build and validation

From the `HENDY-NRO` directory, with JDK 17+ and Apache Ant installed:

```powershell
ant test
ant clean jar
.\run.ps1
```

`ant test` runs repository-integrity checks for the icon pack, PNG signatures, SQL header, and JDK target metadata. It does not replace a full compile or gameplay/protocol test. `ant clean jar` requires all JAR dependencies listed above.

## Icon/resource coverage

The PNGs in `public/assets/aistudio/` are copied by numeric ID into `data/girlkun/icon/x1/` as `<id>.png`. The synchronized set contains IDs 0–724 (725 files). The 290 existing files (IDs 0–289) were byte-identical to the corresponding public assets; the remaining 435 files (IDs 290–724) have now been added.

This is **not yet proof that the full original client icon pack is present**. The existing icon manifest includes references above ID 724, and the original full-size icon archive / additional zoom levels are not present here. Do not distribute this as a complete client asset pack until those missing original resources are recovered and checked.

## Database setup and safety

The SQL snapshot creates 51 tables and contains seed inserts. It has no `DROP TABLE` statements, but it is a schema/data snapshot, not a repeatable migration or a safe production merge. Test it against a new development database first. Back up the existing HENDY database and verify the backup before any production import. The dump targets a database named `hendy`.

The source contains legacy authentication logic that compares the supplied account password directly in the database login query. Registration, game login, and any website/admin login must be migrated together to a modern password-hash format before the service is exposed publicly. This repository update does not change account credentials or production data.

The leaderboard source also calls the SQL function `SPLIT_STR`; it is not defined in `Hendy.sql`. See [sql/README.md](sql/README.md) and the optional compatibility routine before using those leaderboard queries.

## Runtime configuration

Review both `data/girlkun/girlkun.properties` and `data/config/server.properties` for the environment in which the server will run. Set a least-privilege database account and a strong password locally; do not commit production credentials. The code and its external database/network libraries must be checked together before assuming that every property in these files is consumed at runtime.
