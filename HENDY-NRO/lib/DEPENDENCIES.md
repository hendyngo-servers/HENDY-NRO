# External Java libraries

The current source snapshot does not include the dependency binaries below. The exact filenames are referenced by `nbproject/project.properties`. Place authorized copies in this directory before running `ant jar`.

| Required file | Role / source evidence |
|---|---|
| `GirlkunNetwork.jar` | Original Girlkun network/session/message interfaces imported by the server source |
| `girlkundb-1.0.0.jar` | Original Girlkun database/result-set layer imported by the server source |
| `apache-commons-lang.jar` | Apache Commons Lang dependency declared by the NetBeans project |
| `json_simple-1.1.jar` | JSON.simple dependency declared by the NetBeans project and used by the Java source |
| `lombok.jar` | Lombok annotation processor declared by the NetBeans project |
| `okhttp-3.0.0.jar` | OkHttp dependency declared by the NetBeans project |
| `okio-1.6.0.jar` | Okio dependency declared by the NetBeans project |

The GitHub `main` tree does not contain these seven `lib/` JARs. A shared original-source backup lists six of them by name (all except `lombok.jar`), but the binary bytes are not yet available in this workspace for inspection. Do not copy or substitute binaries based only on a filename. The legacy compiled JAR previously tracked on `main` was inspected as a ZIP/JAR archive:

- File size: 3,172,607 bytes; 553 archive entries, including 473 `.class` files.
- All inspected class files have major version 61 (Java 17 bytecode). The manifest says it was created by BellSoft JDK `21.0.13.1+5-LTS`; the build JDK is not the same thing as the class-file target.
- Its manifest `Class-Path` names the same seven external JARs listed above. They are referenced, not embedded; the archive is not a self-contained/fat JAR.
- Compiled classes reference `com.girlkun.network.*`, `org.apache.commons.lang.*` (Commons Lang 2 namespace), and `org.json.simple.*`. The exact binary versions and licenses still need verification against the original project files.

Do not rename this compiled server JAR to one of the dependency filenames. Keep `GirlkunNetwork.jar` and `girlkundb-1.0.0.jar` from the original project or another authorized source; do not replace these custom libraries with guessed alternatives. Although OkHttp/Okio are declared in the manifest, retain them until a full source build proves they are unused.

For public or production distribution, verify the exact artifact versions, source, license, and integrity hashes before adding binaries. Keep proprietary Girlkun libraries from the original project owner or another authorized source. Never commit production credentials or private signing material.


## Source-backup dependency inventory (2026-12-30)

The original shared source backup's `lib/` and `dist/lib/` directory listings both show the six files named above except `lombok.jar`. The listings establish that files with those names are present in the backup folder, not that their bytes are validated. Before adding them here, download and check each artifact's SHA-256, class/package contents, exact version, and license. The custom `GirlkunNetwork.jar` and `girlkundb-1.0.0.jar` must come from the matching original release, not from a guessed Maven replacement.

For this clean-history preview, the legacy compiled `Arriety_HENDY.jar` has been excluded. It is not a dependency library and is not a substitute for the source build.
