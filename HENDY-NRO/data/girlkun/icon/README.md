# Girlkun icon resource directory

The `x1` folder now contains the exact PNG blobs from the repository's `public/assets/aistudio/` directory, saved under numeric filenames:

- `0.png` through `724.png` (725 PNG files).
- IDs 0–289 already existed and were verified to have the same Git blob hashes as their public counterparts.
- IDs 290–724 were added from the corresponding public assets.

The current public asset set only supplies the `x1` files and stops at ID 724. The icon manifest includes references above this range (including sample IDs 927, 938 and 939), so this is not the full original NRO icon pack. No `x2`, `x3`, or `x4` icon directories were present in the source snapshot. Recover the original authorized icon archive and verify the referenced IDs before calling the client resources complete.
