# Phase 0 Toolchain Compatibility Verification — Run 51759519497

Status: **PASS (compile compatibility verified)**  
Scope: Isolated compile compatibility probe only. Does not certify dedicated-server startup, GameTest execution, reproducible builds, or gameplay implementation.

## Execution Identity

| Field | Value |
| --- | --- |
| Workflow | `Phase 0 Fabric compatibility` (`.github/workflows/phase0-fabric-compatibility.yml`) |
| Branch | `phase-0-closure` |
| Commit SHA | `bf44d67fad3f8ecec36a21f5c7b5cf89b107bba2` |
| Run ID | `51759519497` |
| Job ID | `160013825881` (`compile-probe`) |
| Started / Updated (UTC) | `2026-12-25T09:07:31Z` / `2026-12-25T09:08:20Z` |
| Duration | `49s` (Gradle build: `30s`) |
| Conclusion | `success` |
| Run URL | https://github.com/vixttha/Antwork/actions/runs/51759519497 |

## Runner-Observed Exact Toolchain

| Component | Observed Version |
| --- | --- |
| OS | `Linux 7.0.0-1020-azure amd64` (GitHub-hosted `ubuntu-24.04`) |
| Minecraft | `26.4.1` |
| Fabric Loader | `0.20.1` |
| Fabric API | `0.170.1+26.4.1` |
| Fabric Loom | `1.19.7` (stable; snapshot fallback forbidden) |
| Gradle | `9.8.0` (revision `a927be5e08efe79e0b87ada06c762dde6bb9f8b8`) |
| Kotlin (Gradle) | `2.4.10` |
| Groovy (Gradle) | `4.0.33` |
| Ant (Gradle) | `1.10.17` |
| JDK | `Temurin-25.0.5.1+2-LTS` (`openjdk version "25.0.5.1" 2026-11-17 LTS`) |
| `javac` | `25.0.5.1` |

## Artifact & Compiled JAR Verification

| Field | Value |
| --- | --- |
| Artifact Name | `phase0-compatibility-evidence` |
| Artifact ID | `17838432488` |
| Artifact Size (zip) | `2857` bytes |
| Retention / Expiry (UTC) | 7 days (`2027-01-01T09:08:16Z`) |
| Artifact Zip SHA-256 | `0496b78958c3282a0d2314a785c3238b2fbbfaa3799f3a240d9f8af3a9d4a65a` |
| Compiled JAR | `antwork-phase0-probe-0.0.0-probe.jar` (`2028` bytes) |
| Verified Class | `org/antwork/verification/Probe.class` |
| Mod Metadata | `fabric.mod.json` |
| `:verifyProbe` Output | `Verified compile: Loom=1.19.7, Gradle=9.8.0, JDK=25.0.5.1+2-LTS` |

## Ecosystem Verification Addendum (2026-12-25)

- **Code-Stack**: Source located at `vixttha/Code-Stack` (`60546fa78456211b94df660683b11e0e529e7b24`, `v0.0.3.4`). Installed to dedicated branch `Code-Stack` at commit `57b9603fd16f2ab11b65c1e4aeb78fe861cb575b` (35 portable files, no `.github/` workflows, target-owned `install-manifest.json`). Read-only review of `origin/phase-0-closure` (`28f1dfa540dedac22e8d9af6432fb20ec0e5a6e4`) returned `result: pass`, `evidence_paths_bound: 9`, `tracked_entries: 11`, `recommendations: 2` (`REPORT.md` SHA-256 `bfac113bb034699714608da8071bc1a630d3f436443d8d6ccd59b55af36162c0`, `code-stack.json` SHA-256 `8bb63453807e54ffbe9852b1cadaee7d01db01a6471f4768817455022ce32d23`).
- **Provenistem**: Regenerated derived `ideas/INDEX.md` and `features/INDEX.md` via native `python3 -B tools/library.py build` and verified `PASS: 12 ideas, 20 features, index check` (commit `f4a20a1f18ff5206b5dd5f4586b0cf4c4e8298eb` on `Provenistem`).
- **A.R.C.H**: Confirmed distribution `v0.0.1.8` (`9e66bba87b17c284b44f2db30aa2d86e43bf8ac9`, 15 supported predecessors). Not initialized as a consumer canonical workspace (requires explicit owner attestation per `distribution/tools/README.md`).

## Remaining Separate Verification Requirements

- Dedicated-server startup test
- Minecraft GameTest execution
- Gradle Wrapper & dependency lockfile baseline
- Reproducible build verification
- Security scanning integration
- Recovery of complete original frozen `AM-MBA-001`, `AM-002`, `AM-003` documents
- Clause-level obligation reconciliation (`590` indexed)
- Owner-authorized A.R.C.H canonical workspace bootstrap
- Owner-authorized master architecture freeze and v0.0.1 implementation start
