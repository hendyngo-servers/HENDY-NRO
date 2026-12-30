# External JAR Dependencies (`lib/`)

Download these JAR archives from Maven Central into `HENDY-NRO/lib/` before running `ant jar` with MySQL persistence enabled:

| JAR File | Maven Coordinate | Purpose |
| --- | --- | --- |
| `mysql-connector-j.jar` | `com.mysql:mysql-connector-j:8.4.0` | MySQL 8 JDBC driver for `Hendy.sql` |
| `HikariCP.jar` | `com.zaxxer:HikariCP:5.1.0` | High-throughput connection pooling |
| `gson.jar` | `com.google.code.gson:gson:2.11.0` | JSON template & inventory serialization |
| `slf4j-simple.jar` | `org.slf4j:slf4j-simple:2.0.13` | Logging backend for HikariCP |

Note: The core Java source files in `src/` compile with zero third-party compile-time dependencies on JDK 17+. `mysql-connector-j.jar` is only required on the runtime classpath when connecting to a live MySQL instance.
