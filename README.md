# HENDY-NRO

This repository contains the **HENDY-NRO 1.0.1** Java game-server source and the currently available server data/resource files.

## Start here

- [Java server source, build instructions and known blockers](HENDY-NRO/README.md)
- [External library inventory](HENDY-NRO/lib/DEPENDENCIES.md)
- [SQL setup and optional SPLIT_STR compatibility routine](HENDY-NRO/sql/README.md)
- [Girlkun icon resource coverage](HENDY-NRO/data/girlkun/icon/README.md)

The Java project is under `HENDY-NRO/`. The `public/assets/aistudio/` folder is the source set used to synchronize numeric PNG assets into `HENDY-NRO/data/girlkun/icon/x1/`.

## Current verified state

- 379 Java source files under `HENDY-NRO/src/`.
- 725 x1 PNG files with numeric IDs 0–724; the original 290 entries were retained unchanged and 435 missing entries were added from `public/assets/aistudio/`.
- The MySQL/MariaDB dump is named `HENDY-NRO/Hendy.sql` and targets database `hendy`.
- NetBeans/Ant bytecode target is Java 17; JDK 17+ is the intended build baseline, not a claim that every JDK/IDE release has been tested.

## Important incomplete items

This is **not yet a verified complete public release**. The original Girlkun network/database JAR dependencies are absent from `HENDY-NRO/lib/`; the icon manifest references IDs higher than 724; the original `data/girlkun/map/tile_set_info` and binary map/image resources are missing; and no Unity/C# client project is present. The legacy Java authentication flow still compares passwords directly and needs a coordinated account/database migration before public operation.

Do not import the SQL snapshot into a production database without a verified backup and a schema/data review. See the nested README for the full limitations and safety notes.
