# HENDY-NRO runtime dependencies

## Compatibility runtime

`legacy/Arriety_HENDY.jar` is the retained, audited legacy binary. The Maven build places it on the compile/runtime classpath to preserve the original Girlkun compatibility layer. Do not rename it to `GirlkunNetwork.jar` or `girlkundb-1.0.0.jar`; it is a legacy server JAR, not a byte-for-byte copy of either missing original library.

The current build must compile the complete `src/` tree against this JAR. CI is the authority for whether the JAR actually contains every referenced Girlkun network/database class. If compilation reports missing `com.girlkun.network.*`, `com.girlkun.database.*`, or `com.girlkun.result.*` classes, restore the exact authorized original GirlkunNetwork and GirlkunDB JARs from the original project archive. Do not substitute unrelated libraries or guessed binaries.

## Public Maven Central dependencies

Pinned in `pom.xml` and resolved into `target/dependency/`:

| Artifact | Version | Purpose |
|---|---:|---|
| Apache Commons Lang | 2.6 | Legacy `org.apache.commons.lang` API |
| JSON.simple | 1.1.1 | JSON data parsing and serialization |
| OkHttp | 3.0.0 | HTTP helper API retained by the original project |
| Okio | 1.6.0 | OkHttp I/O dependency |
| MySQL Connector/J | 8.0.33 | MySQL JDBC driver |
| Lombok | 1.18.32 | Compile-time annotations and generated accessors |

Run `mvn -B -ntp clean package` to resolve and compile. The NetBeans Ant build runs Maven's dependency-copy goal before compilation. Do not manually download arbitrary JARs from untrusted mirrors.

## Runtime data

The server's legacy database layer reads `data/girlkun/girlkun.properties`. The supplied value for `database.pass` is a placeholder. Use `scripts/run-server.ps1` or `scripts/run-server.sh`; they prepare a temporary copy of the data folder and inject `HENDY_DB_PASSWORD` there, leaving the tracked configuration unchanged.

The MySQL JDBC driver is included in the generated runtime dependency folder. The proprietary Girlkun DB adapter is still required through the retained legacy JAR or the exact authorized original library.
