# Git history cleanup and recovery notes

Date: 2026-12-30

## Clean-history preview

This branch is designed as a non-destructive preview of a clean public history. Its parent is the repository's original root commit `96146bc68a78bd842abd57e6e5d1780562ee4f63`. That root commit's tree contained only the top-level `README.md` (329 bytes). The preview snapshot is based on the sanitized working tree from `d8892536d37e9b3c80c6541c9443306d9c3e3dc1`, not on the sequence of intervening commits.

The preview intentionally excludes `HENDY-NRO/legacy/Arriety_HENDY.jar`. That binary was inspected for archive structure and bytecode level, but its embedded constant strings have not been fully security-audited. It should not be republished merely because the current source files have been cleaned.

The current `HENDY-NRO/Hendy.sql` is the sanitized public snapshot previously reviewed: dynamic account/player/payment/history/admin rows were removed from the current file. It is not an in-place production migration. No live database was accessed.

## Important limitation

Creating this preview branch does **not** clean the repository while the old commits remain reachable from `main`. The old history includes credentials and private operational/database records. All affected passwords, bot credentials, payment-provider keys, and other tokens must be revoked or rotated; do not repeat them in tickets or commit messages.

The `main` branch remains unchanged at `d8892536d37e9b3c80c6541c9443306d9c3e3dc1`. Do not distribute the repository from `main` as a clean public release. Replacing `main` with this preview would rewrite published history and change commit IDs. It should happen only after owners and collaborators are informed, credentials are rotated, local clones/forks are accounted for, and the final snapshot is reviewed. Rewriting refs also cannot guarantee that forks, cached pages, or old clones no longer contain the data; Git hosting support may be needed for sensitive-data purge requests.

## Drive backup handling

The shared backup inventory shows useful source candidates, but also explicitly includes real configuration files and SQL snapshots containing account-related records/IP addresses. Do not mirror the whole Drive folder or expose its share link from this public repository. Only copy source code, authorized dependency binaries, and matching raw runtime assets after checksum and content validation. Exclude real database credentials, NetBeans private preferences, original account/player dumps, web access/payment logs, and unrelated website files.

## Remaining recovery gates

- Retrieve the exact six listed dependency JARs and locate the missing `lombok.jar`; record SHA-256, class/package contents, version and license.
- Retrieve and verify all four `HENDY-GAME-DATA-PART-*-OF-4.zip` volumes and the separate `icon.rar`; inspect archive paths before extraction.
- Verify `XUNGLORD_HOIUC_SHE_BY_GWEN.rar` before classifying it as a Unity/C# client source. No Unity/C# project has yet been verified.
- Run a full `ant clean jar` and an isolated server startup/login/client protocol test after dependencies and assets are restored.
- Do not label the player download release complete until the above gates pass.
