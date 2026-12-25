"""Development-only branch rehearsal. No real installation, network, or remote writes."""
import argparse
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = "DISTRIBUTION-MANIFEST.json"
PROFILES = {"basic": (25, {"basic"}), "tools": (28, {"basic", "tools"}),
            "full": (35, {"basic", "tools", "full"})}
TARGET = "refs/heads/adoption"
MAIN = "refs/heads/main"
OTHER = "refs/heads/untouched"
ENV = {**os.environ, "PYTHONDONTWRITEBYTECODE": "1", "PYTHONUTF8": "1",
       "GIT_AUTHOR_NAME": "Synthetic rehearsal", "GIT_AUTHOR_EMAIL": "fixture@example.invalid",
       "GIT_COMMITTER_NAME": "Synthetic rehearsal", "GIT_COMMITTER_EMAIL": "fixture@example.invalid"}
for key in tuple(ENV):
    if key.startswith("GIT_") and key not in {"GIT_AUTHOR_NAME", "GIT_AUTHOR_EMAIL",
                                            "GIT_COMMITTER_NAME", "GIT_COMMITTER_EMAIL"}:
        ENV.pop(key)
ENV.pop("PYTHONPATH", None)


def require(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def run_git(repo, *args, data=None, index=None, check=True):
    env = dict(ENV)
    if index is not None:
        env["GIT_INDEX_FILE"] = str(index)
    result = subprocess.run(["git", *args], cwd=repo, env=env, input=data,
                            capture_output=True, timeout=90)
    if check and result.returncode:
        raise ValueError("git " + args[0] + ": " + result.stderr.decode("utf-8", "replace"))
    return result.stdout if check else result


def git_text(repo, *args, **kwargs):
    return run_git(repo, *args, **kwargs).decode("utf-8").strip()


def tree_entries(repo, revision):
    out = {}
    for entry in filter(None, run_git(repo, "ls-tree", "-rz", revision).split(b"\0")):
        meta, name = entry.split(b"\t", 1)
        mode, kind, blob = meta.decode("ascii").split()
        require(kind == "blob", "unexpected fixture tree entry")
        out[name.decode("utf-8")] = (mode, blob)
    return out


def refs(repo):
    return dict(line.split(" ", 1) for line in git_text(
        repo, "for-each-ref", "--format=%(refname) %(objectname)").splitlines())


def snapshot(root):
    return {p.relative_to(root).as_posix(): p.read_bytes()
            for p in root.rglob("*") if p.is_file()}


def safe_paths(names):
    folded = set()
    for name in names:
        p = PurePosixPath(name)
        require(name == p.as_posix() and not p.is_absolute() and bool(p.parts)
                and all(part not in ("", ".", "..") for part in p.parts)
                and "\\" not in name and ":" not in name,
                "unsafe path: " + name)
        require(name.casefold() not in folded, "ambiguous case path: " + name)
        folded.add(name.casefold())
    for name in folded:
        require(not any(parent.as_posix() in folded for parent in PurePosixPath(name).parents
                        if parent.as_posix() != "."), "file/ancestor collision: " + name)


def select(source, source_sha, expected_digest, profile):
    require(re.fullmatch(r"[0-9a-f]{40}", source_sha) is not None
            and git_text(ROOT, "rev-parse", "HEAD") == source_sha,
            "source revision mismatch")
    prefix = source.relative_to(ROOT).as_posix()
    committed = tree_entries(ROOT, source_sha + ":" + prefix)
    raw = (source / MANIFEST).read_bytes()
    require(digest(raw) == expected_digest, "manifest digest mismatch")
    value = json.loads(raw)
    require(value["version"] == "v0.0.2.32", "expected .32 manifest identity")
    count, groups = PROFILES[profile]
    selected = {MANIFEST: raw}
    rows = [row for row in value["files"] if row["group"] in groups]
    safe_paths([MANIFEST, *(row["path"] for row in rows)])
    for row in rows:
        path = row["path"]
        data = (source / path).read_bytes()
        require((len(data), digest(data)) == (row["size_bytes"], row["sha256"]),
                "payload digest/size mismatch: " + path)
        selected[path] = data
    require(len(selected) == count, "profile inventory mismatch")
    for name, data in selected.items():
        mode, blob = committed[name]
        require(mode == "100644" and run_git(ROOT, "cat-file", "blob", blob) == data,
                "selected committed bytes differ: " + name)
    return selected


def planner(source, dest, profile, pin):
    result = subprocess.run([sys.executable, "-B", str(source / "tools/adopter.py"),
                             str(dest), "--source", str(source), "--profile", profile,
                             "--expect-manifest-sha256", pin],
                            cwd=ROOT, env=ENV, capture_output=True, text=True,
                            encoding="utf-8", timeout=120)
    return result.returncode, json.loads(result.stdout)


def validate(source, destination, action):
    result = subprocess.run([sys.executable, "-B", str(source / "tools/library.py"),
                             action, "--root", str(destination)], cwd=ROOT, env=ENV,
                            capture_output=True, text=True, encoding="utf-8", timeout=120)
    require(result.returncode == 0, result.stdout + result.stderr)


def marker(text):
    matches = re.findall(r"<!-- agent-capability:v1\s*(\{[^\n]*\})\s*-->", text)
    require(bool(matches), "UNVERIFIED: absent marker")
    values = [json.loads(m) for m in matches]
    require(all(v == values[0] for v in values), "UNVERIFIED: conflicting markers")
    value = values[0]
    require(value["schema_version"] == 1 and value["id"] == "provenistem"
            and value["branch"] == "Provenistem" and value["discovery"] == "read-only"
            and value["authority"] == "owner" and value["required_ecosystem_tools"] == [],
            "UNVERIFIED: marker identity")
    safe_paths([value["entrypoint"]])
    return value


def discover(text, available):
    value = marker(text)
    require(value["entrypoint"] in available, "UNVERIFIED: missing entrypoint")
    return value["entrypoint"]


class Host:
    """Fixture-only Git object construction; publish only by expected-old ref lease."""
    def __init__(self, root):
        self.repo = root / "git"
        self.repo.mkdir()
        run_git(self.repo, "init", "--bare", "--initial-branch=main")
        self.index = root / "index"
        self.base = self.commit(None, {"host/README.md": b"host-owned\n"})
        for ref in (MAIN, TARGET, OTHER):
            run_git(self.repo, "update-ref", ref, self.base, "0" * 40)

    def commit(self, parent, additions):
        safe_paths(list(additions))
        if parent is None:
            run_git(self.repo, "read-tree", "--empty", index=self.index)
        else:
            run_git(self.repo, "read-tree", parent, index=self.index)
        for path, data in sorted(additions.items()):
            blob = git_text(self.repo, "hash-object", "-w", "--stdin", data=data)
            run_git(self.repo, "update-index", "--add", "--cacheinfo",
                    "100644", blob, path, index=self.index)
        tree = git_text(self.repo, "write-tree", index=self.index)
        args = ["commit-tree", tree, "-m", "Synthetic adoption rehearsal"]
        if parent is not None:
            args += ["-p", parent]
        return git_text(self.repo, *args)

    def target(self, ref, expected, authorized=True, guarded=True):
        require(ref.startswith("refs/heads/") and ref == TARGET,
                "explicit authorized refs/heads/adoption required; no fallback")
        require(authorized and guarded, "missing permission or guarded writer")
        actual = refs(self.repo).get(ref)
        require(actual is not None, "missing target; obtain explicit creation approval")
        require(actual == expected, "stale target; re-preview exact head")
        return actual

    def preview(self, ref, expected, selected, authorized=True, guarded=True):
        self.target(ref, expected, authorized, guarded)
        existing = tree_entries(self.repo, expected)
        safe_paths(list(existing) + list(selected))
        return {"ref": ref, "expected": expected, "paths": sorted(selected),
                "dispositions": {name: "ADD" for name in selected},
                "digests": {name: digest(data) for name, data in selected.items()},
                "writes": False}

    def publish(self, preview, additions, authorized=True, guarded=True):
        require(authorized and guarded, "missing permission or guarded writer")
        require(preview["ref"] == TARGET and preview["paths"] == sorted(additions),
                "preview mismatch")
        require(preview["digests"] == {name: digest(data) for name, data in additions.items()},
                "preview payload mismatch; re-preview exact bytes")
        candidate = self.commit(preview["expected"], additions)
        result = run_git(self.repo, "update-ref", TARGET, candidate, preview["expected"],
                         check=False)
        require(result.returncode == 0, "stale target lease; re-preview")
        return candidate


class Rehearsal(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix="provenistem-branch-")
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.host = Host(self.root)
        self.source = SOURCE
        self.sha = git_text(ROOT, "rev-parse", "HEAD")
        self.pin = digest(run_git(ROOT, "show", self.sha + ":packages/provenistem/" + MANIFEST))
        self.assertEqual(digest((SOURCE / MANIFEST).read_bytes()), self.pin)
        self.source_before = snapshot(SOURCE)
        self.before = refs(self.host.repo)

    def tearDown(self):
        self.assertEqual(snapshot(SOURCE), self.source_before)

    def unchanged(self):
        self.assertEqual(refs(self.host.repo), self.before)

    def selected(self, profile="basic"):
        return select(self.source, self.sha, self.pin, profile)

    def addition(self, profile="basic"):
        return {"library/" + name: data for name, data in self.selected(profile).items()}

    def assert_delta(self, old, new, additions):
        before, after = tree_entries(self.host.repo, old), tree_entries(self.host.repo, new)
        self.assertEqual(set(after) - set(before), set(additions))
        self.assertEqual({k: after[k] for k in before}, before)
        for name, data in additions.items():
            mode, blob = after[name]
            self.assertEqual(mode, "100644")
            self.assertEqual(run_git(self.host.repo, "cat-file", "blob", blob), data)
        self.assertEqual(refs(self.host.repo), {**self.before, TARGET: new})

    def test_exact_profiles(self):
        for profile, (count, _) in PROFILES.items():
            with self.subTest(profile=profile):
                selected = self.selected(profile)
                dest = self.root / ("absent-" + profile)
                code, plan = planner(self.source, dest, profile, self.pin)
                self.assertEqual(code, 0)
                self.assertEqual(plan["status"], "NEW_DESTINATION")
                self.assertFalse(plan["writes"])
                self.assertEqual({e["path"]: e["action"] for e in plan["entries"]},
                                 {k: "ADD" for k in selected})
                self.assertEqual(len(selected), count)
                self.assertFalse(dest.exists())
                self.assertEqual(selected["ideas/records/.gitkeep"], b"")
                self.assertEqual(selected["features/records/.gitkeep"], b"")
                additions = {"library/" + k: v for k, v in selected.items()}
                # Construct independent profile trees without moving any fixture ref.
                candidate = self.host.commit(self.host.base, additions)
                entries = tree_entries(self.host.repo, candidate)
                self.assertEqual(set(entries) - {"host/README.md"}, set(additions))
                for name, data in additions.items():
                    self.assertEqual(entries[name][0], "100644")
                    self.assertEqual(run_git(self.host.repo, "cat-file", "blob", entries[name][1]), data)
        self.unchanged()

    def test_first_records_and_preview(self):
        additions = self.addition()
        preview = self.host.preview(TARGET, self.host.base, additions)
        self.assertEqual(preview["paths"], sorted(additions))
        self.assertFalse(preview["writes"])
        self.unchanged()
        changed = dict(additions)
        changed["library/README.md"] += b"\nchanged after preview\n"
        with self.assertRaisesRegex(ValueError, "preview payload mismatch"):
            self.host.publish(preview, changed)
        self.unchanged()
        installed = self.host.publish(preview, additions)
        self.assert_delta(self.host.base, installed, additions)
        dest = self.root / "record-work"
        for name, data in self.selected().items():
            path = dest / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
        records = {}
        for section, kind in (("ideas", "idea"), ("features", "feature")):
            value = json.loads((dest / "templates" / (kind + ".example.json")).read_bytes())
            if kind == "feature":
                value["idea_ids"] = ["IDEA-000001"]
            path = section + "/records/" + value["id"] + ".json"
            data = (json.dumps(value, indent=2) + "\n").encode("utf-8")
            (dest / path).write_bytes(data)
            records["library/" + path] = data
        # Browser-style manual index construction: use starter table and records,
        # not the product generator. Optional check below verifies the result.
        for section in ("ideas", "features"):
            singular = "idea" if section == "ideas" else "feature"
            ident = "IDEA-000001" if section == "ideas" else "FEAT-000001"
            row = json.loads(records["library/" + section + "/records/" + ident + ".json"])
            path = dest / section / "INDEX.md"
            title = row["title"]
            implementation = row["implementation_status"].replace("_", r"\_")
            line = f"| [{ident}](records/{ident}.json) | {title} | {row['lifecycle_status']} | {implementation} |\n"
            prior = path.read_text(encoding="utf-8")
            prior = prior.replace(f"No canonical {singular} records yet.",
                                  f"Generated from canonical {singular} records.")
            path.write_bytes((prior + line).encode("utf-8"))
            records["library/" + section + "/INDEX.md"] = path.read_bytes()
        validate(self.source, dest, "check")
        self.assertNotIn("tools/library.py", self.selected())
        print("USABILITY_MANUAL_RECORDS_PASS", "synthetic Basic copy; manual record/index construction")
        # The fixture explicitly authorizes derived-index edits after copy.
        new = self.host.commit(installed, records)
        run_git(self.host.repo, "update-ref", TARGET, new, installed)
        entries = tree_entries(self.host.repo, new)
        self.assertEqual(refs(self.host.repo), {**self.before, TARGET: new})
        for name, data in records.items():
            self.assertEqual(run_git(self.host.repo, "cat-file", "blob", entries[name][1]), data)
        feature = json.loads(records["library/features/records/FEAT-000001.json"])
        self.assertEqual(feature["idea_ids"], ["IDEA-000001"])
        self.assertIn(b"records/IDEA-000001.json", records["library/ideas/INDEX.md"])
        self.assertIn(b"records/FEAT-000001.json", records["library/features/INDEX.md"])
        print("USABILITY_AGENT_PREVIEW_READBACK_PASS", "same-agent synthetic guarded ref and canonical record readback")

    def test_preserve_existing_host(self):
        dest = self.root / "existing"
        values = {"docs/ADOPTION.md": b"host docs\n", "ideas/records/IDEA-000001.json": b"host record\n",
                  "ideas/INDEX.md": b"host index\n", "LICENSE": b"host license\n",
                  "features/schema/v1/feature.schema.json": b"host schema\n"}
        for name, data in values.items():
            path = dest / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
        before = snapshot(dest)
        code, plan = planner(self.source, dest, "full", self.pin)
        self.assertEqual(code, 1)
        self.assertFalse(plan["writes"])
        actions = {e["path"]: e["action"] for e in plan["entries"]}
        self.assertEqual(actions["ideas/INDEX.md"], "KEEP_HOST")
        for name in ("docs/ADOPTION.md", "LICENSE", "features/schema/v1/feature.schema.json"):
            self.assertEqual(actions[name], "REVIEW_LOCAL_DIFFERENCE")
        self.assertEqual(snapshot(dest), before)
        self.unchanged()

    def test_missing_target(self):
        run_git(self.host.repo, "update-ref", "-d", TARGET, self.host.base)
        before = refs(self.host.repo)
        with self.assertRaisesRegex(ValueError, "missing target"):
            self.host.preview(TARGET, self.host.base, self.addition())
        self.assertEqual(refs(self.host.repo), before)

    def test_stale_target(self):
        additions = self.addition()
        preview = self.host.preview(TARGET, self.host.base, additions)
        concurrent = self.host.commit(self.host.base, {"concurrent.txt": b"preserve me"})
        run_git(self.host.repo, "update-ref", TARGET, concurrent, self.host.base)
        before = refs(self.host.repo)
        with self.assertRaisesRegex(ValueError, "stale target lease"):
            self.host.publish(preview, additions)
        self.assertEqual(refs(self.host.repo), before)

    def test_ambiguous_target(self):
        run_git(self.host.repo, "update-ref", "refs/tags/adoption", self.host.base)
        before = refs(self.host.repo)
        with self.assertRaisesRegex(ValueError, "explicit authorized"):
            self.host.preview("adoption", self.host.base, self.addition())
        self.assertEqual(refs(self.host.repo), before)

    def test_wrong_source_pin(self):
        for sha, pin in (("0" * 40, self.pin), (self.sha, "0" * 64)):
            with self.assertRaisesRegex(ValueError, "mismatch"):
                select(self.source, sha, pin, "basic")
        dest = self.root / "wrong"
        code, plan = planner(self.source, dest, "basic", "0" * 64)
        self.assertEqual(code, 2)
        self.assertFalse(plan["writes"])
        self.assertNotIn("entries", plan)
        self.assertFalse(dest.exists())
        altered = self.root / "altered-source"
        import shutil
        shutil.copytree(self.source, altered)
        payload = altered / "README.md"
        payload.write_bytes(payload.read_bytes() + b"\nchanged fixture\n")
        code, plan = planner(altered, dest, "basic", self.pin)
        self.assertEqual(code, 2)
        self.assertFalse(plan["writes"])
        self.assertNotIn("entries", plan)
        self.assertFalse(dest.exists())
        self.unchanged()

    def test_authority_and_guard(self):
        additions = self.addition()
        for ref, auth, guard in ((MAIN, True, True), (TARGET, False, True),
                                 (TARGET, True, False)):
            with self.assertRaises(ValueError):
                self.host.preview(ref, self.host.base, additions, auth, guard)
        preview = self.host.preview(TARGET, self.host.base, additions)
        for auth, guard in ((False, True), (True, False)):
            with self.assertRaisesRegex(ValueError, "permission or guarded"):
                self.host.publish(preview, additions, auth, guard)
        self.unchanged()

    def test_destination_collision(self):
        dest = self.root / "collision"
        (dest / "README.md").mkdir(parents=True)
        (dest / "LICENSE").write_bytes(b"local")
        before = snapshot(dest)
        code, plan = planner(self.source, dest, "basic", self.pin)
        self.assertEqual(code, 1)
        self.assertEqual({e["path"]: e["action"] for e in plan["entries"]}["README.md"],
                         "CONFLICT_DIRECTORY")
        self.assertEqual(snapshot(dest), before)
        self.assertTrue((dest / "README.md").is_dir())
        marker_path = dest / "ideas/library.yaml"
        marker_path.parent.mkdir()
        marker_path.write_bytes(b"foreign")
        before = snapshot(dest)
        code, plan = planner(self.source, dest, "basic", self.pin)
        self.assertEqual(code, 2)
        self.assertEqual(plan["status"], "NAMESPACE_COLLISION")
        self.assertEqual(snapshot(dest), before)
        self.unchanged()

    def test_unsafe_paths(self):
        for paths in (["../escape"], ["A", "a"], ["one", "one/two"], ["x\\y"]):
            with self.assertRaises(ValueError):
                safe_paths(paths)
        dest = self.root / "blocked"
        dest.mkdir()
        (dest / "ideas").write_bytes(b"not directory")
        before = snapshot(dest)
        code, plan = planner(self.source, dest, "basic", self.pin)
        self.assertEqual(code, 2)
        self.assertFalse(plan["writes"])
        self.assertNotIn("entries", plan)
        self.assertEqual(snapshot(dest), before)
        self.unchanged()

    def test_interrupted_rehearsal(self):
        additions = self.addition()
        first = {"library/README.md": additions["library/README.md"]}
        preview = self.host.preview(TARGET, self.host.base, first)
        partial = self.host.publish(preview, first)
        before = refs(self.host.repo)
        with self.assertRaisesRegex(ValueError, "stale target"):
            self.host.preview(TARGET, self.host.base, additions)
        with self.assertRaisesRegex(ValueError, "ambiguous case path"):
            self.host.preview(TARGET, partial, additions)
        remaining = {k: v for k, v in additions.items() if k not in first}
        next_preview = self.host.preview(TARGET, partial, remaining)
        self.assertEqual(next_preview["paths"], sorted(remaining))
        self.assertEqual(refs(self.host.repo), before)
        self.assertEqual(run_git(self.host.repo, "show", partial + ":library/README.md"),
                         first["library/README.md"])

    def test_discovery_and_integrity_claims(self):
        root_text = (self.source / "README.md").read_text(encoding="utf-8")
        guide = (self.source / "LIBRARY-AGENT-GUIDE.md").read_text(encoding="utf-8")
        main_text = (ROOT / "README.md").read_text(encoding="utf-8")
        self.assertEqual(marker(root_text), marker(guide))
        self.assertEqual(marker(root_text)["entrypoint_base"], "package-root")
        self.assertNotIn("entrypoint_base", marker(main_text))
        self.assertEqual(discover(root_text, self.selected()), "LIBRARY-AGENT-GUIDE.md")
        self.assertEqual(discover(root_text + guide, self.selected()), "LIBRARY-AGENT-GUIDE.md")
        nested = {"packages/provenistem/LIBRARY-AGENT-GUIDE.md": guide}
        self.assertEqual(marker(main_text)["entrypoint"], "README.md")
        self.assertEqual(discover(main_text, {"README.md": main_text}), "README.md")
        # Preserve historical nested-entrypoint compatibility as a distinct fixture.
        legacy_main = main_text.replace('"entrypoint":"README.md"',
                                        '"entrypoint":"packages/provenistem/LIBRARY-AGENT-GUIDE.md"')
        self.assertEqual(discover(legacy_main, nested), "packages/provenistem/LIBRARY-AGENT-GUIDE.md")
        # Distinguish independent rejection reasons; a missing guide must not
        # accidentally make conflict or unsafe-path assertions pass.
        bare = "LIBRARY-AGENT-GUIDE.md"
        nested_path = "packages/provenistem/LIBRARY-AGENT-GUIDE.md"
        self.assertEqual(marker(legacy_main)["entrypoint"], nested_path)
        synthetic_nested = root_text.replace('"entrypoint":"LIBRARY-AGENT-GUIDE.md"',
                                             '"entrypoint":"packages/provenistem/LIBRARY-AGENT-GUIDE.md"')
        self.assertEqual(discover(synthetic_nested, nested), nested_path)
        unsafe = root_text.replace('"entrypoint":"LIBRARY-AGENT-GUIDE.md"',
                                   '"entrypoint":"../escape"')
        for text, available, error in (
                (main_text, {}, "UNVERIFIED: missing entrypoint"),
                (main_text, nested, "UNVERIFIED: missing entrypoint"),
                (legacy_main, {}, "UNVERIFIED: missing entrypoint"),
                (root_text, nested, "UNVERIFIED: missing entrypoint"),
                (root_text + synthetic_nested, {bare: guide, nested_path: guide},
                 "UNVERIFIED: conflicting markers"),
                (unsafe, {"../escape": guide}, "unsafe path"),
                ("no declaration", nested, "UNVERIFIED: absent marker")):
            with self.assertRaisesRegex(ValueError, error):
                discover(text, available)
        raw = self.selected()["README.md"]
        normalized = raw.replace(b"\n", b"\r\n")
        self.assertNotEqual(digest(raw), digest(normalized),
                            "normalized copy must not certify exact bytes")
        self.unchanged()


SCENARIOS = dict(zip((
    "test_exact_profiles", "test_first_records_and_preview", "test_preserve_existing_host",
    "test_missing_target", "test_stale_target", "test_ambiguous_target",
    "test_wrong_source_pin", "test_authority_and_guard", "test_destination_collision",
    "test_unsafe_paths", "test_interrupted_rehearsal", "test_discovery_and_integrity_claims"),
    ("F%02d" % n for n in range(1, 13))))


class Results(unittest.TextTestResult):
    def addSuccess(self, test):
        super().addSuccess(test)
        print("REHEARSAL", SCENARIOS[test._testMethodName], "PASS", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, required=True)
    args = parser.parse_args()
    SOURCE = args.source.resolve()
    require(SOURCE == (ROOT / "packages/provenistem").resolve(), "fixture source must be candidate package")
    print("REHEARSAL BASIS", git_text(ROOT, "rev-parse", "HEAD"),
          digest((SOURCE / MANIFEST).read_bytes()), "synthetic only", flush=True)
    result = unittest.TextTestRunner(verbosity=2, resultclass=Results).run(
        unittest.defaultTestLoader.loadTestsFromTestCase(Rehearsal))
    sys.exit(0 if result.wasSuccessful() and result.testsRun == 12 and not result.skipped else 1)
