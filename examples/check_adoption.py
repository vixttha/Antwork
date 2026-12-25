"""Ordinary synthetic adoption example, never installs into a real host."""
import argparse
import hashlib
import json
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

source = None
def run(script, args, code=0, cwd=None, package=None):
    cwd = source if cwd is None else cwd
    package = source if package is None else package
    proc = subprocess.run([sys.executable, "-X", "utf8", "-B", str(package / "tools" / script), *args], cwd=cwd, capture_output=True, text=True, encoding="utf-8")
    if proc.returncode != code:
        raise RuntimeError(f"{script} expected {code}, got {proc.returncode}: {proc.stdout[:1000]} {proc.stderr[:1000]}")
    return proc.stdout
def digest(root):
    return {p.relative_to(root).as_posix():hashlib.sha256(p.read_bytes()).hexdigest() for p in root.rglob("*") if p.is_file()}
def main(argv=None):
    global source
    parser = argparse.ArgumentParser(description=__doc__, allow_abbrev=False)
    parser.add_argument("source", type=Path)
    source = parser.parse_args(argv).source.absolute()
    with tempfile.TemporaryDirectory(prefix="provenistem-consumer-") as tmp:
        base = Path(tmp)
        source_before = digest(source)
        manifest_name = "DISTRIBUTION-MANIFEST.json"
        manifest = json.loads((source / manifest_name).read_bytes())
        for profile, count, groups in (("basic",25,{"basic"}),
                                        ("tools",28,{"basic","tools"}),
                                        ("full",35,{"basic","tools","full"})):
            target = base / profile
            args = [str(target), "--source", str(source), "--profile", profile,
                    "--expect-manifest-sha256", source_before[manifest_name]]
            plan = json.loads(run("adopter.py", args))
            assert plan["status"] == "NEW_DESTINATION" and plan["writes"] is False and not target.exists()
            assert len(plan["entries"]) == count and all(e["action"] == "ADD" for e in plan["entries"])
            # Replay the independently documented manifest selection, not planner entries.
            selected = [row for row in manifest["files"] if row["group"] in groups]
            entries = [manifest_name, *(row["path"] for row in selected)]
            assert len(entries) == count and len(set(entries)) == count
            for row in selected:
                path = source / row["path"]
                assert path.stat().st_size == row["size_bytes"] and source_before[row["path"]] == row["sha256"]
            target.mkdir()
            for entry in entries:
                src = source / entry
                dst = target / entry
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src,dst)
            copied = digest(target)
            assert len(copied) == count and set(copied) == {e["path"] for e in plan["entries"]}
            assert all(copied[k] == source_before[k] for k in copied)
            if profile != "basic":
                run("library.py", ["check","--root",str(target),"--expect-empty"],cwd=target,package=target)
            local = target / "docs/ADOPTION.md"
            local.write_text("Synthetic consumer-owned document\n",encoding="utf-8")
            record = target / "ideas/records/IDEA-000001.json"
            shutil.copy2(source / "templates/idea.example.json",record)
            index = target / "ideas/INDEX.md"
            index.write_text("Synthetic consumer-owned index\n",encoding="utf-8")
            before = digest(target)
            existing = json.loads(run("adopter.py",args,code=1))
            actions = {e["path"]:e["action"] for e in existing["entries"]}
            assert existing["writes"] is False and existing["status"] == "EXISTING_DESTINATION"
            assert actions["docs/ADOPTION.md"] == "REVIEW_LOCAL_DIFFERENCE"
            assert actions["ideas/INDEX.md"] == "KEEP_HOST"
            assert before == digest(target)
            print(f"Consumer {profile}: {count} files, exact copy, local record/index/doc preserved")
        assert source_before == digest(source)
    print("Clean consumer adoption passed: Basic, Tools, Full; source unchanged")

if __name__ == "__main__":
    main()
