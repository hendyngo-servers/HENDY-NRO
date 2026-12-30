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

The repository currently contains only `legacy/Arriety_HENDY.jar`; it does not contain these seven `lib/` JARs. The legacy JAR is kept as a historical binary and has not been inspected or proven to contain compatible replacements. Do not rename it to one of the required dependency filenames.

For public or production distribution, verify the exact artifact versions, source, license, and integrity hashes before adding binaries. Keep proprietary Girlkun libraries from the original project owner or another authorized source. Never commit production credentials or private signing material.
