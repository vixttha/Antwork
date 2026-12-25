"""CI-only lifecycle tests. All mutations are confined to temporary Git repositories."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
FROZEN = "ce5f2d77c3f553d702718e27de82cd9e3ea3a178"
HISTORY = "licensing/v0.0.2.7"
REVIEW = "licensing/v0.0.2.21"
PROTECTED = (
    "LICENSE", "packages/provenistem/LICENSE",
    "packages/provenistem/PROVENISTEM-LICENSE.md",
    "packages/provenistem/PROVENISTEM-NOTICE.md",
    "packages/provenistem/tools/license_guard.py",
    "MIT-LICENSE.md", "PROVENISTEM-NOTICE.md", "packages/provenistem/MIT-LICENSE.md",
)

def git(root, *args):
    return subprocess.check_output(["git", "-C", str(root), *args], stderr=subprocess.STDOUT)

class LifecycleTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        for name in PROTECTED:
            target = self.root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / name, target)
        shutil.copytree(ROOT / HISTORY, self.root / HISTORY)
        shutil.copytree(ROOT / REVIEW, self.root / REVIEW)
        git(self.root, "init", "-q")
        git(self.root, "config", "core.autocrlf", "false")
        git(self.root, "config", "user.name", "CI fixture")
        git(self.root, "config", "user.email", "ci@example.invalid")
        self.commit()

    def commit(self):
        git(self.root, "add", "-A")
        git(self.root, "commit", "-qm", "fixture", "--allow-empty")

    def run_check(self, expected, diagnostic=None):
        result = subprocess.run(
            [sys.executable, str(ROOT / "audit/verify_current_licensing.py"), "--root", str(self.root)],
            capture_output=True, text=True, encoding="utf-8", timeout=30,
            env={**os.environ, "PYTHONDONTWRITEBYTECODE": "1"},
        )
        self.assertEqual(result.returncode, expected, result.stdout + result.stderr)
        if diagnostic:
            self.assertIn(diagnostic, result.stdout + result.stderr)
        if expected:
            self.assertNotIn("CURRENT_LICENSING_PASS", result.stdout)
            self.assertNotIn("Traceback", result.stderr)

    def test_clean_and_ordinary_development(self):
        self.run_check(0, "CURRENT_LICENSING_PASS")
        for name in ("README.md", "packages/provenistem/tools/library.py",
                     "packages/provenistem/tests/test_future.py", "packages/provenistem/new-file.txt"):
            p = self.root / name
            p.parent.mkdir(parents=True, exist_ok=True)
            p.write_text("ordinary development\n", encoding="utf-8")
        self.commit()
        self.run_check(0, "CURRENT_LICENSING_PASS")

    def test_each_protected_path_rejects_committed_changes(self):
        for name in PROTECTED:
            with self.subTest(path=name):
                p = self.root / name
                original = p.read_bytes()
                p.write_bytes(original + b"tampered")
                self.commit()
                self.run_check(1, name)
                p.write_bytes(original)
                self.commit()

    def test_dirty_protected_bytes_rejected(self):
        p = self.root / PROTECTED[3]
        p.write_bytes(p.read_bytes() + b"dirty")
        self.run_check(1, PROTECTED[3])

    def test_missing_protected_file_rejected(self):
        (self.root / PROTECTED[0]).unlink()
        self.commit()
        self.run_check(1, PROTECTED[0])

    def test_wrong_working_type_rejected(self):
        p = self.root / PROTECTED[0]
        p.unlink()
        p.mkdir()
        self.run_check(1, PROTECTED[0])

    def test_committed_symlink_mode_rejected(self):
        name = PROTECTED[0]
        sha = git(self.root, "rev-parse", "HEAD:" + name).decode().strip()
        git(self.root, "update-index", "--cacheinfo", "120000," + sha + "," + name)
        git(self.root, "commit", "-qm", "unsafe mode")
        self.run_check(1, name)

    def test_history_changed_rejected(self):
        p = self.root / HISTORY / "README.md"
        p.write_bytes(p.read_bytes() + b"changed")
        self.commit()
        self.run_check(1, HISTORY)

    def test_history_deleted_rejected(self):
        (self.root / HISTORY / "scope.json").unlink()
        self.commit()
        self.run_check(1, HISTORY)

    def test_history_added_rejected(self):
        (self.root / HISTORY / "new.txt").write_text("unexpected", encoding="utf-8")
        self.commit()
        self.run_check(1, HISTORY)

    def test_history_dirty_and_untracked_rejected(self):
        p = self.root / HISTORY / "README.md"
        original = p.read_bytes()
        p.write_bytes(original + b"dirty")
        self.run_check(1, HISTORY)
        p.write_bytes(original)
        (self.root / HISTORY / "extra").mkdir()
        self.run_check(1, HISTORY)

    def test_current_policy_preserves_prior_legal_baseline(self):
        import json
        basis = json.loads((ROOT / REVIEW / "BASELINE-PRESERVATION.json").read_text(encoding="utf-8"))
        prior = basis["historical_archive"]
        self.assertEqual(len(basis["baseline_files"]), 75)
        self.assertEqual(prior["historical_directory"]["tree"], "cc6f098144ccc4b6d9bc4279c9b0170656202f94")
        self.assertEqual(prior["protected_files"]["LICENSE"]["blob"], "2fca5f35039b9b1eb3c3d193219411a9cf0765f1")
        self.assertEqual(prior["protected_files"]["packages/provenistem/PROVENISTEM-NOTICE.md"]["blob"],
                         "81bee270f043dcf473f02eba27b85eccdd6bf836")
        self.run_check(0, "CURRENT_LICENSING_PASS")

    def test_wrong_licensing_scope_binding_rejected(self):
        p = self.root / REVIEW / "RIGHTS-SCHEDULE.json"
        p.write_bytes(p.read_bytes() + b"changed")
        self.commit()
        self.run_check(1, REVIEW)

    def test_transition_archive_integrity(self):
        p = self.root / REVIEW / "INSTALLATION-PERMISSION-REVIEW.md"
        p.write_bytes(p.read_bytes() + b"dirty")
        self.run_check(1, REVIEW)
        shutil.copyfile(ROOT / REVIEW / p.name, p)
        (self.root / REVIEW / "extra").mkdir()
        self.run_check(1, REVIEW)

    def test_workflow_separation(self):
        historical = (ROOT / ".github/workflows/licensing-candidate-review.yml").read_text(encoding="utf-8")
        active = (ROOT / ".github/workflows/validate.yml").read_text(encoding="utf-8")
        events = re.search(r"(?m)^on:\s*\n([\s\S]*?)(?=^[^\s#])", historical)
        self.assertIsNotNone(events)
        self.assertEqual(events.group(1).strip(), "workflow_dispatch:")
        self.assertIn("ref: " + FROZEN, historical)
        self.assertIn("git rev-parse HEAD", historical)
        self.assertNotIn("verify_operative.py", active)
        # Match the actual unconditional step in the portable-package job, not a comment.
        # Deliberately enforce the small, existing block-style workflow contract.
        self.assertRegex(active, r"(?m)^  portable-package:\s*$")
        job = re.search(r"(?ms)^  portable-package:[ \t]*\n(.*?)(?=^  \S|\Z)", active)
        self.assertIsNotNone(job, "portable-package job missing")
        steps = re.search(r"(?ms)^    steps:[ \t]*\n(.*?)(?=^    \S|\Z)", job.group(1))
        self.assertIsNotNone(steps, "portable-package steps missing")
        blocks = re.split(r"(?m)^      - ", steps.group(1))[1:]
        required = (
            "name: Verify current compatibility with exact legacy MIT input\n"
            "        working-directory: .\n"
            "        run: python audit/verify_legacy_upgrade.py"
        )
        self.assertEqual(sum(block.rstrip() == required for block in blocks), 1,
                         "legacy upgrade executable step missing or changed")
        self.assertTrue((ROOT / "audit/verify_legacy_upgrade.py").is_file())
        for item in ("push:", "pull_request:", "workflow_dispatch:", "verify_current_licensing.py", "test_ci_lifecycle"):
            self.assertIn(item, active)


    def test_rt036_licensing_rejects_linked_root(self):
        alias = self.root.parent / (self.root.name + "-alias")
        try:
            alias.symlink_to(self.root, target_is_directory=True)
        except (OSError, NotImplementedError) as exc:
            self.skipTest("directory symlinks unavailable: " + str(exc))
        self.addCleanup(alias.unlink)
        result = subprocess.run(
            [sys.executable, "-B", str(ROOT / "audit/verify_current_licensing.py"),
             "--root", str(alias)], capture_output=True, text=True, timeout=30)
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertNotIn("CURRENT_LICENSING_PASS", result.stdout)
        self.assertNotIn("Traceback", result.stderr)

    def test_rt036_licensing_rejects_staged_protected_deletion(self):
        git(self.root, "rm", "--cached", "--", PROTECTED[0])
        self.run_check(1, PROTECTED[0])

    def test_rt042_licensing_rejects_hardlinked_notice(self):
        path = self.root / PROTECTED[0]
        alias = self.root / "synthetic-alias"
        try:
            os.link(path, alias)
        except (OSError, NotImplementedError) as exc:
            self.skipTest("hardlinks unavailable: " + str(exc))
        self.run_check(1, PROTECTED[0])

    def test_rt043_independent_verifier_steps_are_executable(self):
        active = (ROOT / ".github/workflows/validate.yml").read_text(encoding="utf-8")
        job = re.search(r"(?ms)^  portable-package:[ \t]*\n(.*?)(?=^  \S|\Z)", active)
        self.assertIsNotNone(job)
        steps = re.search(r"(?ms)^    steps:[ \t]*\n(.*?)(?=^    \S|\Z)", job.group(1))
        self.assertIsNotNone(steps)
        blocks = re.split(r"(?m)^      - ", steps.group(1))[1:]
        for name, script in (
            ("Verify current protected licensing before product imports", "verify_current_licensing.py"),
            ("Verify complete committed distribution before product imports", "verify_distribution_manifest.py"),
        ):
            with self.subTest(script=script):
                required = ("name: " + name + "\n"
                            "        working-directory: .\n"
                            "        run: python audit/" + script)
                self.assertEqual(sum(block.rstrip() == required for block in blocks), 1)


class ExampleImportTests(unittest.TestCase):
    def test_rt032_examples_are_import_safe(self):
        code = "import runpy,sys; path=sys.argv[1]; sys.argv=['fixture']; runpy.run_path(path,run_name='import_fixture')"
        for script in ("check_walkthrough.py", "check_adoption.py"):
            with self.subTest(script=script):
                result = subprocess.run([sys.executable, "-B", "-c", code,
                                         str(ROOT / "examples" / script)],
                                        capture_output=True, text=True, timeout=30)
                self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
                self.assertEqual(result.stdout, "")


class DistributionVerifierTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name) / "repo"
        self.root.mkdir()
        shutil.copytree(ROOT / "packages/provenistem", self.root / "packages/provenistem")
        (self.root / "audit").mkdir()
        shutil.copyfile(ROOT / "audit/verify_distribution_manifest.py",
                        self.root / "audit/verify_distribution_manifest.py")
        git(self.root, "init", "-q")
        git(self.root, "config", "core.autocrlf", "false")
        git(self.root, "config", "user.name", "CI fixture")
        git(self.root, "config", "user.email", "ci@example.invalid")
        git(self.root, "add", "-A")
        git(self.root, "commit", "-qm", "synthetic fixture")

    def check(self, expected, *args):
        result = subprocess.run(
            [sys.executable, "-B", str(self.root / "audit/verify_distribution_manifest.py"), *args],
            capture_output=True, text=True, encoding="utf-8", timeout=60)
        self.assertEqual(result.returncode, expected, result.stdout + result.stderr)
        if expected:
            self.assertNotIn("DISTRIBUTION_MANIFEST_PASS", result.stdout)
            self.assertNotIn("Traceback", result.stderr)
        return result

    def test_clean_distribution_fixture(self):
        self.check(0)

    def test_rt043_staged_manifest_deletion_rejected(self):
        git(self.root, "rm", "--cached", "--", "packages/provenistem/DISTRIBUTION-MANIFEST.json")
        self.check(1)

    def test_rt043_linked_packages_parent_rejected(self):
        original = self.root / "packages"
        moved = self.root.parent / "moved"
        original.rename(moved)
        try:
            original.symlink_to(moved, target_is_directory=True)
        except (OSError, NotImplementedError) as exc:
            moved.rename(original)
            self.skipTest("directory symlinks unavailable: " + str(exc))
        try:
            self.check(1)
            self.check(1, "--emit")
        finally:
            original.unlink()
            moved.rename(original)

    def test_rt042_hardlinked_distribution_payload_rejected(self):
        path = self.root / "packages/provenistem/README.md"
        try:
            os.link(path, self.root / "synthetic-alias")
        except (OSError, NotImplementedError) as exc:
            self.skipTest("hardlinks unavailable: " + str(exc))
        self.check(1)
        self.check(1, "--emit")


if __name__ == "__main__":
    unittest.main()
