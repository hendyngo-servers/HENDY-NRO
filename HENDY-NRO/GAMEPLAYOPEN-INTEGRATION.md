# gameplayopen.zip integration notes

- The ZIP's current working directory contains only four Java sources; its Git history includes 216 Java files on the old MEDUSA/Girlkun `server_local` branch from 2022-12-14.
- Most old sources have fully-qualified classes already present in the newer HENDY code, despite some different folder names. The old Pet class also conflicts with the current player Pet API. Do not merge the old src tree wholesale.
- Eight JARs were assembled for the prepared build package: seven from `lib.zip` plus okio 1.6.0 from gameplayopen. Lombok 1.18.48 from gameplayopen is used in place of 1.18.24 because 1.18.24 fails on JDK 21.
- GirlkunDB loads only `data/config/girlkundb.properties` and `girlkun.database.*`; JDBC driver class inside the library is `com.mysql.jdbc.Driver`.
- The prepared downloadable build package restores tile_set_info, supplemental metadata, loose PNGs and three RAR archives. The binary RAR assets are not committed to this public Git branch pending redistribution-rights review; the extraction script expects them in data/girlkun/recovered-archives/. The map1 RAR has 161 `tile_map_data` files but the current manifest has 187 maps; missing IDs: 39, 40, 41, 78, 95, 101, 116, 121, 125, 126, 130, 134, 145, 150, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183, 184, 185, 186.
- Unity .sln/.csproj/.unity files were not found. No placeholder map/client source was generated.
- Build verified on JDK 21 / Ant 1.10.15: 367 Java files compiled, JAR packaged, 740 offline checks passed. Live DB and gameplay were not tested.
