#!/usr/bin/env python3
"""Create the sanitized HENDY-NRO 1.0.1 source distribution ZIP."""
from __future__ import annotations
import hashlib, json, re, shutil, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROJECT = ROOT / "HENDY-NRO"
OUTPUT = ROOT / "output"
STAGING = OUTPUT / ".staging"
PACKAGE_NAME = "HENDY-NRO-1.0.1-source"
ZIP_PATH = OUTPUT / f"{PACKAGE_NAME}.zip"
EXPECTED_SOURCE_COUNT = 379
EXPECTED_ICON_COUNT = 725
REQUIRED_FILES = (
    "build.xml", "manifest.mf", "Hendy.sql", "README.md",
    "nbproject/project.properties", "src/com/girlkun/server/ServerManager.java",
    "test/RepositoryIntegrityTestRunner.java",
    "data/girlkun/girlkun.properties", "data/config/server.properties",
)
REQUIRED_LIBRARIES = (
    "GirlkunNetwork.jar", "girlkundb-1.0.0.jar", "apache-commons-lang.jar",
    "json_simple-1.1.jar", "lombok.jar", "okhttp-3.0.0.jar", "okio-1.6.0.jar",
)
NOTES = """# HENDY-NRO 1.0.1 source distribution

This ZIP contains the current HENDY-NRO Java server source tree, NetBeans/Ant
project metadata, available server data and assets, the SQL development
snapshot, and the retained legacy compiled JAR. It does not contain Git history.

## Build and test status

- The repository integrity suite (ant test) passed in GitHub Actions on JDK 17.
- That suite checks x1 icon IDs and PNG decoding, public SQL seed policy,
  Java target metadata, and runtime configuration. It does not compile the
  complete game server or test login, database, networking, or gameplay.
- The full server build is blocked because seven original external JARs listed
  in HENDY-NRO/lib/DEPENDENCIES.md are not included. Restore authorized copies
  before running ant clean jar.
- Java source/bytecode target is 17. JDK 17+ is the intended baseline; every
  JDK and NetBeans version has not been independently certified.
- The legacy JAR is a reference binary, not a substitute for the seven
  dependencies and not a source-code replacement.

## Local configuration

For safety, this distribution copy replaces database.pass in
HENDY-NRO/data/girlkun/girlkun.properties and db.password in
HENDY-NRO/data/config/server.properties with CHANGE_ME. This does not modify
the Git repository's original files. Set local development credentials
outside version control before running a server.

## Known completeness and security limitations

- Earlier commits reachable from the public GitHub main history contain
  account/player/payment data and legacy helper-bot credentials. This ZIP
  excludes Git history, but does not clean the public repository history.
  Treat historical credentials as exposed and rotate/revoke them.
- Legacy game login compares submitted passwords directly with database
  values. Coordinate a password-hash migration across registration, game
  login, and website/admin authentication before exposing a public server.
- The original Unity/C# client project is not present in this source snapshot.
  Original binary map resources and data/girlkun/map/tile_set_info are also
  missing; x1 PNG coverage does not prove the full client asset pack is present.
- Hendy.sql is a 51-table development bootstrap snapshot for a new database,
  not a production migration or merge script. Never import it over a live
  database without a verified backup and schema/data review.

## Open in Apache NetBeans

Open the HENDY-NRO folder as an existing Ant project. Run ant test for
repository-integrity checks. Run ant clean jar only after restoring all seven
authorized dependencies. A green integrity check is not proof that the
complete server starts or that the game is playable.
"""

def fail(message: str) -> None:
    raise SystemExit(f"PACKAGE ERROR: {message}")

def ignore_entries(directory: str, names: list[str]) -> set[str]:
    ignored: set[str] = set()
    excluded_dirs = {".git", "build", "dist", "log", "out", "target"}
    excluded_files = {".DS_Store", "Thumbs.db"}
    for name in names:
        path = Path(directory) / name
        if name in excluded_dirs or name in excluded_files:
            ignored.add(name)
        elif path.is_file() and path.suffix.lower() in {".class", ".log", ".tmp", ".swp"}:
            ignored.add(name)
    return ignored

def sanitize_property(path: Path, key: str) -> None:
    content = path.read_text(encoding="utf-8")
    pattern = re.compile(rf"(?mi)^(\s*{re.escape(key)}\s*=\s*).*$")
    content, count = pattern.subn(r"\1CHANGE_ME", content)
    if count != 1:
        fail(f"Expected exactly one {key} setting in {path}, found {count}")
    path.write_text(content, encoding="utf-8", newline="")

def validate_icon_pack(directory: Path) -> int:
    if not directory.is_dir():
        fail(f"Missing icon directory: {directory}")
    ids: set[int] = set()
    count = 0
    for path in directory.iterdir():
        if not path.is_file() or path.suffix.lower() != ".png":
            continue
        match = re.fullmatch(r"(\d+)\.png", path.name, flags=re.IGNORECASE)
        if not match:
            fail(f"Unexpected non-numeric x1 icon filename: {path.name}")
        icon_id = int(match.group(1))
        if icon_id in ids:
            fail(f"Duplicate icon ID: {icon_id}")
        ids.add(icon_id)
        if path.read_bytes()[:8] != b"\x89PNG\r\n\x1a\n":
            fail(f"Invalid PNG signature: {path}")
        count += 1
    expected = set(range(EXPECTED_ICON_COUNT))
    if ids != expected:
        fail(f"x1 icon IDs do not exactly cover 0..724; missing={sorted(expected-ids)[:10]}")
    return count

def main() -> int:
    if not PROJECT.is_dir():
        fail(f"Project directory is missing: {PROJECT}")
    for relative in REQUIRED_FILES:
        if not (PROJECT / relative).is_file():
            fail(f"Required project file is missing: {relative}")
    source_count = sum(1 for _ in (PROJECT / "src").rglob("*.java"))
    if source_count != EXPECTED_SOURCE_COUNT:
        fail(f"Expected {EXPECTED_SOURCE_COUNT} Java source files, found {source_count}")
    icon_count = validate_icon_pack(PROJECT / "data/girlkun/icon/x1")
    if icon_count != EXPECTED_ICON_COUNT:
        fail(f"Expected {EXPECTED_ICON_COUNT} x1 PNG icons, found {icon_count}")
    legacy_jar = PROJECT / "legacy/Arriety_HENDY.jar"
    if not zipfile.is_zipfile(legacy_jar):
        fail("The retained legacy/Arriety_HENDY.jar is not a valid ZIP/JAR archive")

    if STAGING.exists():
        shutil.rmtree(STAGING)
    STAGING.mkdir(parents=True, exist_ok=True)
    staged_project = STAGING / "HENDY-NRO"
    shutil.copytree(PROJECT, staged_project, ignore=ignore_entries)
    sanitize_property(staged_project / "data/girlkun/girlkun.properties", "database.pass")
    sanitize_property(staged_project / "data/config/server.properties", "db.password")

    for path, key in (
        (staged_project / "data/girlkun/girlkun.properties", "database.pass"),
        (staged_project / "data/config/server.properties", "db.password"),
    ):
        content = path.read_text(encoding="utf-8")
        match = re.search(rf"(?mi)^\s*{re.escape(key)}\s*=\s*(.*)$", content)
        if not match or match.group(1).strip() != "CHANGE_ME":
            fail(f"Credential sanitization did not persist for {key}")

    OUTPUT.mkdir(parents=True, exist_ok=True)
    if ZIP_PATH.exists():
        ZIP_PATH.unlink()
    notes_path = STAGING / "README-DISTRIBUTION.md"
    notes_path.write_text(NOTES, encoding="utf-8", newline="")
    file_count = 0
    with zipfile.ZipFile(ZIP_PATH, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        archive.write(notes_path, arcname="README-DISTRIBUTION.md")
        for path in sorted(staged_project.rglob("*")):
            if path.is_file():
                archive.write(path, arcname=(Path("HENDY-NRO") / path.relative_to(staged_project)).as_posix())
                file_count += 1

    with zipfile.ZipFile(ZIP_PATH, "r") as archive:
        bad_entry = archive.testzip()
        if bad_entry is not None:
            fail(f"ZIP CRC verification failed at {bad_entry}")
        names = archive.namelist()
        if "README-DISTRIBUTION.md" not in names or "HENDY-NRO/build.xml" not in names:
            fail("ZIP is missing distribution notes or Ant build file")

    digest = hashlib.sha256(ZIP_PATH.read_bytes()).hexdigest()
    checksum = OUTPUT / f"{PACKAGE_NAME}.zip.sha256"
    checksum.write_text(f"{digest}  {ZIP_PATH.name}\n", encoding="ascii")
    missing_libraries = [name for name in REQUIRED_LIBRARIES if not (PROJECT / "lib" / name).is_file()]
    report = {
        "package": ZIP_PATH.name,
        "sha256": digest,
        "zip_bytes": ZIP_PATH.stat().st_size,
        "archive_files": file_count + 1,
        "java_source_files": source_count,
        "x1_png_icons": icon_count,
        "missing_external_libraries": missing_libraries,
        "credential_values_sanitized_in_package_copy": ["database.pass", "db.password"],
        "full_server_build_available": not missing_libraries,
        "git_history_included": False,
    }
    (OUTPUT / f"{PACKAGE_NAME}.manifest.json").write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )
    print(json.dumps(report, indent=2, ensure_ascii=False))
    if missing_libraries:
        print("NOTICE: source ZIP created; full Java server build remains blocked by missing original libraries.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
