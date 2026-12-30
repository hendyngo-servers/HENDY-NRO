# SQL setup and compatibility

## Public-release database snapshot

`../Hendy.sql` targets database `hendy`, defines 51 tables, and retains static game-template seeds. It intentionally omits dynamic or user-specific seed rows from `account`, `player`, `adminpanel`, `mbbank_log`, `history_gold`, `history_transaction`, `clan_sv1`, `giftcode`, `posts` and `pariry_session`.

The `account` and `player` tables are created empty. No default user/admin, password, API key, bank account detail, player inventory, clan membership, gift code or player transaction history is shipped in the public SQL dump. Configure the first administrator through a controlled local process after reviewing the existing registration and authentication code.

This file is a development bootstrap schema plus static game data; it is not a backup, repeatable migration or production merge script. Import it only into a new development database. For a production change, back up and verify the active HENDY database, compare every table/column/index/constraint, and preserve existing account, character, inventory, wallet and transaction rows.

## Missing leaderboard function

The Java source in `com.girlkun.server.Manager` calls `SPLIT_STR(...)` in leaderboard SQL. The current `Hendy.sql` dump does not define that function. Before enabling those leaderboard queries:

1. Run `SHOW FUNCTION STATUS WHERE Db = DATABASE() AND Name = 'SPLIT_STR';`.
2. If the function does not exist and the database account is authorized to create routines, import `compat/001_split_str.sql`.
3. If it already exists, do not re-create or replace it without reviewing the existing definition.

The compatibility SQL does not drop tables, accounts or player data. Creating a stored function may require the database administrator to grant `CREATE ROUTINE` and satisfy the database server's routine-creator policy.
