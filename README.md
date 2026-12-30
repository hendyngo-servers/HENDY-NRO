# HENDY-NRO

This repository contains the **HENDY-NRO 1.0.1** Java game-server source and the currently available server data/resource files.

## Start here

- [Java server source, build instructions and known blockers](HENDY-NRO/README.md)
- [External library inventory](HENDY-NRO/lib/DEPENDENCIES.md)
- [SQL setup and optional SPLIT_STR compatibility routine](HENDY-NRO/sql/README.md)
- [Available x1 icon files](HENDY-NRO/data/girlkun/icon/x1/)

The Java project is under `HENDY-NRO/`. The available PNG files are stored directly in `HENDY-NRO/data/girlkun/icon/x1/`; the temporary `public/assets/aistudio/` import folder was removed after synchronization.

## Current verified state

- 379 Java source files under `HENDY-NRO/src/`.
- 725 x1 PNG files with numeric IDs 0–724; the original 290 entries were retained unchanged and 435 missing entries were added from `public/assets/aistudio/`.
- The MySQL/MariaDB dump is `HENDY-NRO/Hendy.sql`, targets database `hendy`, defines 51 tables and retains static game-template seed data.
- NetBeans/Ant bytecode target is Java 17; JDK 17+ is the intended build baseline, not a claim that every JDK/IDE release has been tested.

## Public-history security gate

Although the current `Hendy.sql` snapshot has been sanitized, earlier commits reachable from the public `main` history contain account/player/payment/admin rows and legacy helper-bot connection credentials. Updating the current files does **not** remove those old blobs from Git history. Treat every credential, password, token, and bank/payment value present in those historical commits as exposed: rotate/revoke them before any public deployment.

The repository is not safe to advertise as a clean public-source release until its history has been rewritten from a sanitized tree (or a new clean public repository has been created), then all old public references/caches/forks have been reviewed. This is a history-changing operation and should be coordinated with every collaborator; it has not been force-pushed in this update.

## Important incomplete items

This is **not yet a verified complete public release**. The original Girlkun network/database JAR dependencies are absent from `HENDY-NRO/lib/`; the full original icon pack and zoom levels beyond x1 are not confirmed; the original `data/girlkun/map/tile_set_info` and binary map/image resources are missing; and no Unity/C# client project is present. The legacy Java authentication flow still compares passwords directly and needs a coordinated account/database migration before public operation.

Do not import the SQL snapshot into a production database without a verified backup and a schema/data review. See the nested README for the full limitations and safety notes.


## Security and source recovery

See [the clean-history review notes](SECURITY-HISTORY-CLEANUP.md) for the current history-remediation status and the inventory of authentic source/data backups found on 2026-12-30. The branch is a review snapshot only; `main` has not been force-updated.
