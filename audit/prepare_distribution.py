#!/usr/bin/env python3
"""Prepare exact portable ZIP profiles locally; never upload or publish."""
import argparse
import hashlib
import json
from pathlib import Path
import sys
import tempfile
import zipfile

sys.dont_write_bytecode = True
import verify_distribution_manifest as verifier


def digest(data):
    return hashlib.sha256(data).hexdigest()


def prepare(output):
    verifier.verify()
    source = verifier.git("rev-parse", "HEAD").decode().strip()
    tree = verifier.git("rev-parse", "HEAD:packages/provenistem").decode().strip()
    prefix = "HEAD:packages/provenistem/"
    raw = verifier.git("show", prefix + verifier.MANIFEST)
    manifest = json.loads(raw)
    files = {verifier.MANIFEST: raw}
    for row in manifest["files"]:
        data = verifier.git("show", prefix + row["path"])
        verifier.require(len(data) == row["size_bytes"] and digest(data) == row["sha256"],
                         "archive payload identity differs: " + row["path"])
        files[row["path"]] = data
    sums = {}
    for profile, groups in (("basic", {"basic"}), ("tools", {"basic", "tools"}),
                            ("full", {"basic", "tools", "full"})):
        names = sorted([verifier.MANIFEST] + [row["path"] for row in manifest["files"]
                                              if row["group"] in groups])
        verifier.require(len(names) == manifest["profiles"][profile], "wrong profile size")
        name = f"provenistem-{manifest['version']}-{profile}.zip"
        path = output / name
        # Stored entries and fixed metadata make output independent of compression
        # library versions and checkout timestamps. No adopter data enters ZIPs.
        with zipfile.ZipFile(path, "x", compression=zipfile.ZIP_STORED) as archive:
            for member in names:
                info = zipfile.ZipInfo(member, date_time=(1980, 1, 1, 0, 0, 0))
                info.create_system = 3
                info.external_attr = 0o100644 << 16
                archive.writestr(info, files[member])
        with zipfile.ZipFile(path) as archive:
            verifier.require(archive.namelist() == names and archive.testzip() is None,
                             "archive inventory or CRC differs")
            for member in names:
                verifier.require(archive.read(member) == files[member],
                                 "archive readback differs: " + member)
        sums[name] = digest(path.read_bytes())
    receipt = {"version": manifest["version"], "source_commit": source,
               "package_tree": tree, "manifest_sha256": digest(raw),
               "archives": sums, "distribution_authority": "NOT_ASSERTED"}
    (output / "SHA256SUMS").write_text(
        "".join(f"{value}  {name}\n" for name, value in sorted(sums.items())),
        encoding="ascii", newline="\n")
    (output / "PREPARATION-RECEIPT.json").write_text(
        json.dumps(receipt, indent=2, sort_keys=True) + "\n",
        encoding="utf-8", newline="\n")
    verifier.verify()
    return receipt


def main():
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check", action="store_true", help="create and compare disposable ZIPs; retain nothing")
    mode.add_argument("--output-dir", type=Path, help="new local directory outside checkout")
    args = parser.parse_args()
    try:
        if args.check:
            with tempfile.TemporaryDirectory() as tmp:
                left, right = Path(tmp) / "left", Path(tmp) / "right"
                left.mkdir()
                right.mkdir()
                receipt = prepare(left)
                verifier.require(receipt == prepare(right), "archive receipts are not reproducible")
                verifier.require(all((left / f.name).read_bytes() == f.read_bytes()
                                     for f in right.iterdir()), "archive bytes differ across rebuild")
        else:
            out = args.output_dir.absolute()
            verifier.require(not out.exists() and not out.is_symlink(),
                             "output directory must not already exist")
            verifier.require(not out.resolve().is_relative_to(verifier.ROOT.resolve()),
                             "output directory must be outside checkout")
            verifier.verify()
            out.mkdir()
            receipt = prepare(out)
        print("PUBLICATION_PREPARATION_PASS", json.dumps(receipt, sort_keys=True))
        return 0
    except (ValueError, OSError, KeyError, RuntimeError, zipfile.BadZipFile) as exc:
        print("PUBLICATION_PREPARATION_FAIL:", exc, file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
