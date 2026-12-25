# Verification and evidence

[Back to README](../../../README.md) · [Reproduce](DEVELOPMENT.md) · [Mechanical boundaries](MECHANICAL-CORE.md)

**Evidence cutoff:** 2026-12-25, integrated product commit [0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d). The version of this documentation is v0.0.1; the verified product is v0.0.2. The two are independent. Neither is a published gameplay release.

## Revision and scope

[PR #1](https://github.com/vixttha/Antwork/pull/1) merged candidate `7ceb54835933b8d922f43f7dd4f9cba1229992aa` into `v0.0.1-foundation` at `85e2d5dce3beb1fb4d7c481895e2d20e22d55c26`. Its merged tree matched that candidate. Post-merge [run 51830420155](https://github.com/vixttha/Antwork/actions/runs/51830420155) failed because the old workflow expected the .1 JAR and V001 marker. This result is retained, not called a pass. Workflow-only correction `0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d` passed [run 51830640480](https://github.com/vixttha/Antwork/actions/runs/51830640480). Main was not changed by this documentation work.

## Map each claim to its test

| Claim | What actually ran | Evidence |
| --- | --- | --- |
| 185 unit and boundary scenarios | `unitTest`, repeated in the clean builds | [Build job](https://github.com/vixttha/Antwork/actions/runs/51830640480/job/160238430126) |
| Two reproducible JARs | Two clean builds, compare SHA-256 | [Build job](https://github.com/vixttha/Antwork/actions/runs/51830640480/job/160238430126) |
| Dedicated server runtime | Startup smoke, ready marker, server completion | [Build job](https://github.com/vixttha/Antwork/actions/runs/51830640480/job/160238430126) |
| Mechanical cycle GameTests | Runtime and lifecycle marker assertions | [GameTest job](https://github.com/vixttha/Antwork/actions/runs/51830640480/job/160238430337) |
| Mechanical law and governance | Source scan and obligation inventory check | [Security job](https://github.com/vixttha/Antwork/actions/runs/51830640480/job/160238430335) |
| First documented developer task | Native README navigation plus exact pinned checkout `unitTest` replay | [README draft run](https://github.com/vixttha/Antwork/actions/runs/51831494247) |

All three integrated jobs ran successfully on public Ubuntu. Unit counts are counts of named scenarios, not code-coverage percentages. The GameTests exercise Java lifecycle and mechanical primitives, not player-facing anthill gameplay. No unmeasured performance, real-world calibration or Windows runtime qualification is claimed.

## Artifact verification

Both clean builds produced the same JAR SHA-256:

```text
33347c0cde340fd4c6598ccb415b73bcc44dadf38932f695d937f26d2ce9e6ea
```

For a JAR produced from the pinned checkout, compare its digest:

```bash
sha256sum build/libs/antwork-0.0.2.jar
```

```powershell
Get-FileHash build/libs/antwork-0.0.2.jar -Algorithm SHA256
```

Open the exact [integrated run](https://github.com/vixttha/Antwork/actions/runs/51830640480) and inspect its revision, event and job logs before trusting an artifact. GitHub's run artifact ZIP digest is not the JAR digest. Build and GameTest artifacts are separate retained bundles; their recorded expiry is 2027-01-01 UTC, seven days after this run. Expired artifacts do not erase the historical source and run identity. A passing run on another commit is not proof for a new revision.

## CI behavior

The [integrated workflow](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/.github/workflows/v0.0.1-foundation-ci.yml) runs on the foundation branch for specified source, docs, Gradle and workflow path changes, and supports manual dispatch. It uses read-only contents permission and bash within independent Ubuntu jobs; a skipped job or path-filtered push is not a pass. A newer push may require a new exact-revision run. Do not infer success from a queued workflow, cached result, old branch badge or absent job. Build and verification logs are not a published mod release.

## Exclusions

- No downloadable gameplay release or acceptance of the 590 historical obligations.
- No biome world generation, visible ants, occupied nests, playable colony interaction or player trust implementation in this baseline.
- No public performance benchmark, screenshots, biological calibration, Windows replay or independently witnessed fresh-agent walkthrough.
