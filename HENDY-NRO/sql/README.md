# SQL setup and compatibility

## Main schema snapshot

`../Hendy.sql` targets the `hendy` database and contains 51 `CREATE TABLE` statements plus seed inserts. It has no `DROP TABLE` statements, but that does not make it a safe production migration: existing rows, unique keys, and foreign keys can still conflict with the seed data or schema. Import into a new development database first. For any production operation, take and verify a database backup, inspect the schema diff, and preserve the current account/player data.

## Missing leaderboard function

The Java source in `com.girlkun.server.Manager` calls `SPLIT_STR(...)` in leaderboard SQL. The current `Hendy.sql` dump does not define that function. Before enabling those leaderboard queries:

1. Run `SHOW FUNCTION STATUS WHERE Db = DATABASE() AND Name = 'SPLIT_STR';`.
2. If the function does not exist and the database account is authorized to create routines, import `compat/001_split_str.sql`.
3. If it already exists, do not re-create or replace it without reviewing the existing definition.

The compatibility SQL does not drop tables, accounts, or player data. Creating a stored function may require the database administrator to grant `CREATE ROUTINE` and, where binary logging is enabled, satisfy the server's routine-creator policy.
