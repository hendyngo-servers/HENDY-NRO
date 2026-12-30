# SQL setup and compatibility

## Public-release database snapshot

`../Hendy.sql` targets database `hendy`, defines 51 tables, and retains static game-template seeds. It intentionally omits dynamic or user-specific seed rows from `account`, `player`, `adminpanel`, `mbbank_log`, `history_gold`, `history_transaction`, `clan_sv1`, `giftcode`, `posts` and `pariry_session`.

The `account` and `player` tables are created empty. No default user/admin, password, API key, bank account detail, player inventory, clan membership, gift code or player transaction history is shipped in the public SQL dump. Configure the first administrator through a controlled local process after reviewing the existing registration and authentication code.

This file is a development bootstrap schema plus static game data; it is not a backup, repeatable migration or production merge script. Import it only into a new development database. For a production change, back up and verify the active HENDY database, compare every table/column/index/constraint, and preserve existing account, character, inventory, wallet and transaction rows.

## Public-history security gate

Although the current `Hendy.sql` snapshot has been sanitized, earlier commits reachable from the public `main` history contain account/player/payment/admin rows and legacy helper-bot connection credentials. Updating the current files does **not** remove those old blobs from Git history. Treat every credential, password, token, and bank/payment value present in those historical commits as exposed: rotate/revoke them before any public deployment.

The repository is not safe to advertise as a clean public-source release until its history has been rewritten from a sanitized tree (or a new clean public repository has been created), then all old public references/caches/forks have been reviewed. This is a history-changing operation and should be coordinated with every collaborator; it has not been force-pushed in this update.

## Missing leaderboard function

The Java source in `com.girlkun.server.Manager` calls `SPLIT_STR(...)` in leaderboard SQL. The current `Hendy.sql` dump does not define that function. Before enabling those leaderboard queries:

1. Run `SHOW FUNCTION STATUS WHERE Db = DATABASE() AND Name = 'SPLIT_STR';`.
2. If the function does not exist and the database account is authorized to create routines, import `compat/001_split_str.sql`.
3. If it already exists, do not re-create or replace it without reviewing the existing definition.

The compatibility SQL does not drop tables, accounts or player data. Creating a stored function may require the database administrator to grant `CREATE ROUTINE` and satisfy the database server's routine-creator policy.
