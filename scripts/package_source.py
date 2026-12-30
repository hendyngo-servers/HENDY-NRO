#!/usr/bin/env python3
"""Create the sanitized NROHENDY 1.0.2 source distribution ZIP."""
from __future__ import annotations
import hashlib, json, re, shutil, sys, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROJECT = ROOT / "HENDY-NRO"
OUTPUT = ROOT / "output"
STAGING = OUTPUT / ".staging"
PACKAGE_NAME = "NROHENDY-1.0.2-source"
ZIP_PATH = OUTPUT / f"{PACKAGE_NAME}.zip"
EXPECTED_SOURCE_COUNT = 379
EXPECTED_ICON_COUNT = 725
REQUIRED_FILES = (
    "build.xml", "manifest.mf", "Hendy.sql", "README.md",
    "nbproject/project.properties", "src/com/girlkun/server/ServerManager.java",
    "test/RepositoryIntegrityTestRunner.java",
    "data/girlkun/girlkun.properties", "data/config/girlkundb.properties.example",\n    "scripts/setup-db-config.ps1", "scripts/extract-game-assets.ps1",\n    "GAMEPLAYOPEN-INTEGRATION.md", "test/DatabaseSmokeTest.java",
)
REQUIRED_LIBRARIES = (
    "GirlkunNetwork.jar", "girlkundb-1.0.0.jar", "apache-commons-lang.jar",
    "json_simple-1.1.jar", "lombok.jar", "okhttp-3.0.0.jar", "okio-1.6.0.jar", "rxjava-3.1.6.jar",
)
NOTES = """# NROHENDY 1.0.2 source distribution

This ZIP contains the HENDY-NRO Java source under the NROHENDY project identity. Git history is excluded. Supplied dependencies and gameplayopen assets are included when present in the source tree.

## Build
- Open the project folder in Apache NetBeans as a Java with Ant project.
- Run ant clean jar and ant test with JDK 17+ and Apache Ant 1.10+.
- The prepared local build compiled 367 active Java sources on JDK 21 and passed 740 offline integrity checks.
- 12 event/map Java files with incompatible APIs are preserved separately in the prepared package or excluded from Ant compilation in the branch.

## Database
GirlkunDB reads data/config/girlkundb.properties using girlkun.database.* keys. Create it locally with scripts/setup-db-config.ps1. The live credential file is excluded from Git and packages. ant db-test runs SELECT 1 against configured staging MySQL; it was not run without staging credentials.

Hendy.sql is a 51-table development snapshot, not a production migration. Legacy direct password comparison must be migrated before public operation.

## Assets and limitations
The supplied map1.rar contains tile binary files for 161 of 187 manifest maps. The remaining IDs are documented in GAMEPLAYOPEN-INTEGRATION.md. No complete Unity/C# project was found in gameplayopen.zip.

Review redistribution rights for proprietary Girlkun libraries before publishing. Historical Git commits contain potentially exposed data; rotate credentials and clean history before production.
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
    # The real GirlkunDB config is local and must never be copied into a source package.
    local_db_config = staged_project / "data/config/girlkundb.properties"
    if local_db_config.exists():
        local_db_config.unlink()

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
        "java_sources_compiled_by_ant": source_count - 12,
        "x1_png_icons": icon_count,
        "missing_external_libraries": missing_libraries,
        "local_database_credentials_excluded": True,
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
