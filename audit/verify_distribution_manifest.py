"""Independent CI-only exact portable distribution check; no product imports."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import stat
import subprocess
import sys

ROOT = Path(__file__).absolute().parents[1]
PACKAGE = ROOT / "packages/provenistem"
MANIFEST = "DISTRIBUTION-MANIFEST.json"
MAX_MANIFEST = 64 * 1024
MAX_FILE = 8 * 1024 * 1024
MAX_TOTAL = 32 * 1024 * 1024
# Independent frozen .21 payload inventory. The manifest cannot enlarge it.
PAYLOAD = (
    "LIBRARY-AGENT-GUIDE.md",
    "LICENSE",
    "MIT-LICENSE.md",
    "PROVENISTEM-LICENSE.md",
    "PROVENISTEM-NOTICE.md",
    "README.md",
    "docs/ADOPTION.md",
    "docs/ISOLATION.md",
    "docs/LIFECYCLE.md",
    "docs/ONE-WAY-BOUNDARY.md",
    "docs/PORTABILITY-AND-MODULE-CONTRACT.json",
    "docs/PORTABILITY-AND-MODULE-CONTRACT.md",
    "docs/PRODUCT-SCOPE-LOCK.md",
    "docs/PROVENANCE.md",
    "features/INDEX.md",
    "features/README.md",
    "features/records/.gitkeep",
    "features/schema/v1/feature.schema.json",
    "ideas/INDEX.md",
    "ideas/README.md",
    "ideas/records/.gitkeep",
    "ideas/schema/v1/idea.schema.json",
    "templates/feature.example.json",
    "templates/idea.example.json",
    "tests/test_adopter_profiles.py",
    "tests/test_hardening.py",
    "tests/test_library.py",
    "tests/test_modularity_contract.py",
    "tests/test_one_way_boundary.py",
    "tests/test_unicode_index_integrity.py",
    "tests/test_v002_six_team_repairs.py",
    "tools/adopter.py",
    "tools/library.py",
    "tools/license_guard.py",
)


def require(condition, message):
    if not condition:
        raise ValueError(message)


def git(*args):
    result = subprocess.run(["git", *args], cwd=ROOT, capture_output=True,
                            timeout=90, check=True)
    return result.stdout


def plain(path, directory=False):
    info = path.lstat()
    return (not stat.S_ISLNK(info.st_mode) and
            not (getattr(info, "st_file_attributes", 0) &
                 getattr(stat, "FILE_ATTRIBUTE_REPARSE_POINT", 0)) and
            (stat.S_ISDIR(info.st_mode) if directory else
             stat.S_ISREG(info.st_mode) and info.st_nlink == 1))


def check_directory_chain(path):
    for part in (*reversed(path.absolute().parents), path.absolute()):
        require(plain(part, directory=True), "unsafe distribution directory: " + str(part))


def read_file(path, limit):
    require(plain(path), "unsafe distribution file: " + str(path))
    with path.open("rb") as stream:
        data = stream.read(limit + 1)
    require(len(data) <= limit, "distribution file exceeds limit")
    return data


def check_working_inventory(allow_missing_manifest=False):
    check_directory_chain(PACKAGE)
    required = set(PAYLOAD) | {MANIFEST}
    dirs = {Path(name).parent.as_posix() for name in required}
    dirs |= {parent.as_posix() for name in required for parent in Path(name).parents}
    found = set()
    def visit(directory):
        require(plain(directory, directory=True), "unsafe distribution directory")
        with os.scandir(directory) as entries:
            for entry in entries:
                path = Path(entry.path)
                name = path.relative_to(PACKAGE).as_posix()
                if name in dirs:
                    visit(path)
                else:
                    require(name in required and plain(path), "unexpected or unsafe distribution entry: " + name)
                    found.add(name)
    visit(PACKAGE)
    require(found == required or (allow_missing_manifest and found == set(PAYLOAD)),
            "distribution working-tree inventory differs")


def canonical(data):
    return (json.dumps(data, sort_keys=True, ensure_ascii=True, indent=2,
                       allow_nan=False) + "\n").encode("utf-8")


def build_manifest(payload):
    require(set(payload) == set(PAYLOAD), "payload set differs from fixed inventory")
    require(sum(len(data) for data in payload.values()) <= MAX_TOTAL, "payload budget exceeded")
    rows = []
    for name in sorted(payload):
        data = payload[name]
        require(len(data) <= MAX_FILE, "payload exceeds file budget: " + name)
        group = "tools" if name.startswith("tools/") else "full" if name.startswith("tests/") else "basic"
        rows.append({"path": name, "group": group, "size_bytes": len(data),
                     "sha256": hashlib.sha256(data).hexdigest()})
    value = {"schema": "provenistem/distribution-manifest/v1", "product": "Provenistem",
             "version": "v0.0.2.32", "manifest_path": MANIFEST, "digest_algorithm": "sha256",
             "profiles": {"basic": 25, "tools": 28, "full": 35}, "files": rows}
    raw = canonical(value)
    require(len(raw) <= MAX_MANIFEST, "manifest budget exceeded")
    return raw


def verify():
    check_directory_chain(PACKAGE)
    require(Path(os.fsdecode(git("rev-parse", "--show-toplevel").strip())).resolve() == ROOT.resolve(),
            "not the Git checkout root")
    require(not git("diff", "--cached", "--name-only", "-z", "--", "packages/provenistem"),
            "staged distribution changes differ from HEAD")
    expected = set(PAYLOAD) | {MANIFEST}
    entries = {}
    for item in filter(None, git("ls-tree", "-rlz", "HEAD:packages/provenistem").split(b"\0")):
        metadata, raw_name = item.split(b"\t", 1)
        mode, kind, blob, size = metadata.decode("ascii").split()
        name = raw_name.decode("utf-8")
        require(name in expected and name not in entries and kind == "blob"
                and mode == "100644", "unexpected committed distribution entry")
        limit = MAX_MANIFEST if name == MANIFEST else MAX_FILE
        require(0 <= int(size) <= limit, "committed distribution file exceeds limit")
        entries[name] = (blob, int(size))
    require(set(entries) == expected, "committed distribution inventory differs")
    require(sum(size for name, (_, size) in entries.items() if name != MANIFEST) <= MAX_TOTAL,
            "committed payload budget exceeded")
    check_working_inventory()
    data = {}
    for name, (blob, size) in entries.items():
        raw = git("cat-file", "blob", blob)
        require(len(raw) == size and read_file(PACKAGE / name, size) == raw,
                "working distribution bytes differ: " + name)
        data[name] = raw
    manifest = data.pop(MANIFEST)
    require(manifest == build_manifest(data), "manifest does not match independent committed inventory")
    print("DISTRIBUTION_MANIFEST_PASS", git("rev-parse", "HEAD").decode().strip(),
          hashlib.sha256(manifest).hexdigest(), "35 files; no distribution authority")


def main():
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    parser.add_argument("--emit", action="store_true", help="emit finalized working payload manifest to stdout")
    args = parser.parse_args()
    try:
        if args.emit:
            check_working_inventory(allow_missing_manifest=True)
            payload = {}
            total = 0
            for name in PAYLOAD:
                raw = read_file(PACKAGE / name, MAX_FILE)
                total += len(raw)
                require(total <= MAX_TOTAL, "payload budget exceeded")
                payload[name] = raw
            sys.stdout.buffer.write(build_manifest(payload))
        else:
            verify()
    except (ValueError, OSError, subprocess.SubprocessError) as exc:
        print("DISTRIBUTION_MANIFEST_FAIL:", exc, file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
