# HENDY-NRO 1.0.1 — Java Game Server

This repository contains the HENDY-NRO Java game-server source, the Girlkun game-data bundle, and the MySQL/MariaDB schema. The project is an evolution of the existing Girlkun/Medusa codebase; it is not a replacement game implementation.

## Repository layout

- `src/`: Java server source (379 `.java` files in the inspected snapshot).
- `data/girlkun/`: server-side data tables, map/item/mob templates, image-version indexes, text resources, and icon files.
- `data/config/server.properties`: secondary server configuration sample.
- `Hendy.sql`: schema and seed-data snapshot for the `hendy` database.
- `sql/compat/`: optional SQL compatibility routines referenced by the Java source.
- `lib/`: external JARs required by the original NetBeans project; see [lib/DEPENDENCIES.md](lib/DEPENDENCIES.md).
- `legacy/`: legacy binary artifacts are deliberately excluded from this clean-history preview until their embedded constants and provenance are cleared.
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

`ant test` checks the numeric x1 icon range, PNG signatures, SQL public-release policy, Java target metadata and runtime configuration. It does not compile the complete server or test game networking. `ant clean jar` requires all JAR dependencies listed above.

### Inspection of the retained compiled JAR

The tracked `legacy/Arriety_HENDY.jar` is 3,172,607 bytes with 553 archive entries and 473 class files. The class files use major version 61 (Java 17 bytecode), while the manifest records BellSoft JDK `21.0.13.1+5-LTS` as the creator. The manifest explicitly lists all seven external JARs in `Class-Path`; none is embedded in this archive. This binary is useful as a reference artifact, not a replacement for the missing libraries or the Java source.

## Original source recovery inventory (2026-12-30)

A user-provided shared Drive backup has now been inventoried at the directory-name level. It contains an expanded `HENDY-SOURCE-GAME` NetBeans/Ant project with `src/`, `data/`, `lib/`, `dist/`, `nbproject/`, `database/`, and installer/build scripts. Its accompanying SHA-256 text file declares this source archive digest:

```text
ee56aa85ec8575178a147506bc44fc9a387e48f46aa74468bb927e274a26efa6  HENDY-SOURCE-GAME-NETBEANS-FIXED.zip
```

The shared backup also lists four `HENDY-GAME-DATA-PART-*-OF-4.zip` volumes, a separate `icon.rar` (435.4 MB), and a separate `XUNGLORD_HOIUC_SHE_BY_GWEN.rar` (642.4 MB). Its runtime-data instructions state that all four data volumes must be installed before player connections are accepted. Directory listings show the expected raw-data tree names, including map tilesets/tile maps and x1–x4 effect, effdata, mob, mobtemplate, res, img_by_name, item-background, and image-version folders.

**Recovery is not yet complete:** the archives have not been downloaded into this workspace, their archive members and checksums have not been verified here, and no files have been imported into this repository. The separate `XUNGLORD...` archive has not been verified as a Unity/C# source project. The GitHub repository still has only the small 725-file x1 icon subset; the full icon pack has not been extracted or validated.

The shared source backup lists six of the seven JAR names declared by the NetBeans project: `GirlkunNetwork.jar`, `girlkundb-1.0.0.jar`, `apache-commons-lang.jar`, `json_simple-1.1.jar`, `okhttp-3.0.0.jar`, and `okio-1.6.0.jar`. It does not list `lombok.jar`. These are metadata-level sightings only; exact bytes, checksums, versions, licenses, and binary compatibility still require validation before copying them into `lib/`.

Do not copy the Drive backup wholesale: it also lists real `girlkundb.properties` and NetBeans `private.properties` files, and its database import notes describe original SQL snapshots containing account-related rows and IP addresses. Keep real credentials and database snapshots outside public source control. The unrelated `webmx-7` tree contains a legacy PHP website plus logs and uploads; it is not part of the Java game-server source release.

## Related repository audit (2026-12-30)

The connected GitHub repositories were checked for recoverable original client sources:

- `hendyngo-servers/Medusa` currently has only `.gitignore` and `README.md` on `main`; no Medusa Java source or resource tree is present there.
- `hendyngo-servers/source-client` currently has `README.md` and a one-byte `data/icon/x1` blob; it contains no `.cs`, `.sln`, `.csproj`, or `.unity` project files.
- The historical `gameplayopen.zip` entry in `source-client` was a zero-byte Git blob and was deleted in commit `d6ac83d0b3a38e27a1cbd62407898a746d02905a`. It is not a recoverable source archive.

These checks cover the connected repositories examined, not every possible local disk, Drive backup, or external repository. The original Unity/C# project and full raw game assets must be recovered from a genuine source backup; this repository will not synthesize substitutes.

## Icon/resource coverage

The PNGs in `public/assets/aistudio/` are copied by numeric ID into `data/girlkun/icon/x1/` as `<id>.png`. The synchronized set contains IDs 0–724 (725 files). The 290 existing files (IDs 0–289) were byte-identical to the corresponding public assets; the remaining 435 files (IDs 290–724) have now been added.

This is **not yet proof that the full original client icon pack is present**. The x2, x3 and x4 icon directories and additional original icon IDs have not been recovered or verified. Do not distribute this as a complete client asset pack until those missing original resources are recovered and checked.

## Public-history security gate

Although the current `Hendy.sql` snapshot has been sanitized, earlier commits reachable from the public `main` history contain account/player/payment/admin rows and legacy helper-bot connection credentials. Updating the current files does **not** remove those old blobs from Git history. Treat every credential, password, token, and bank/payment value present in those historical commits as exposed: rotate/revoke them before any public deployment.

The repository is not safe to advertise as a clean public-source release until its history has been rewritten from a sanitized tree (or a new clean public repository has been created), then all old public references/caches/forks have been reviewed. This is a history-changing operation and should be coordinated with every collaborator; it has not been force-pushed in this update.

## Database setup and safety

The SQL snapshot creates 51 tables and contains seed inserts. It has no `DROP TABLE` statements, but it is a schema/data snapshot, not a repeatable migration or a safe production merge. Test it against a new development database first. Back up the existing HENDY database and verify the backup before any production import. The dump targets a database named `hendy`.

The source contains legacy authentication logic that compares the supplied account password directly in the database login query. Registration, game login and website/admin authentication must be migrated together to a modern password-hash format before exposing a public server. No production password or account migration has been performed.

The leaderboard source also calls the SQL function `SPLIT_STR`; it is not defined in `Hendy.sql`. See [sql/README.md](sql/README.md) and the optional compatibility routine before using those leaderboard queries.

## Runtime configuration and security blockers

`Manager.loadProperties()` reads the `server.girlkun.*` keys from `data/girlkun/girlkun.properties`. In particular, `server.girlkun.sv1` must be present: the legacy loader builds `DataGame.LINK_IP_PORT` from that key and otherwise fails while taking a substring of an empty value. The checked-in configuration now supplies a local development address; replace it with the correct advertised host before public launch.

The default `server.girlkun.local=true` avoids the legacy startup branch that otherwise updates `last_time_login` and `last_time_logout` for every account. Review that global timestamp update before setting LOCAL=false in production. This update does not change account passwords or player inventories, and no production database was accessed here.

The Medusa helper-bot login is now optional and reads its destination/account from environment variables: `HENDY_BOT_HOST`, `HENDY_BOT_PORT` (default 14445), `HENDY_BOT_USERNAME`, `HENDY_BOT_PASSWORD`, and optional `HENDY_BOT_VERSION` (default 231). Do not put these values in Git or in the public properties file. The bot remains disabled unless host, username, and password are supplied.

Legacy game authentication still compares the supplied password directly against the database value. The account table's password migration must be coordinated across registration, game login, and any website/admin login before public deployment. The required Girlkun network/database JARs are missing here, so the exact runtime handling of the `database.*` properties and DB-password environment injection cannot yet be verified.

The source references `data/girlkun/map/tile_set_info`, but that file is not present in this snapshot; the map directories contain JSON manifests/indexes rather than the original binary map/image files. The original Unity/C# client files are also absent. Do not create placeholder map data or claim the client/resource bundle is complete.
