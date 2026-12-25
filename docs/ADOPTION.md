# Adoption and upgrade

For host-managed linked records, use the [dedicated, default or local profile](../HOST-PROFILES.md). The branch copy instructions below apply to the portable distribution.

For the authoritative checkpoint and production status, see the [product overview](../README.md) and [version history](VERSION-HISTORY.md). Historical evidence remains pinned to its original source. This guide is the canonical current onboarding entry for both humans and coding agents; the linked product contracts remain authoritative.

## Current official .32 distribution

Use the **[official v0.0.2.32 release](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.32)** as the current authorized stable distribution:

- **Exact source commit:** `9e0308b01b1276869eeb3021b748da3677ff4ce5`
- **Manifest SHA-256 (`DISTRIBUTION-MANIFEST.json`):** `c1a5ce5626d35bac75690944dcd61399c28aa490747bf36bd52334f75d556c84`
- **Published assets:** `provenistem-v0.0.2.32-basic.zip`, `provenistem-v0.0.2.32-tools.zip`, `provenistem-v0.0.2.32-full.zip`, `SHA256SUMS`, and `PREPARATION-RECEIPT.json`

Download the selected release ZIP together with `SHA256SUMS` and `PREPARATION-RECEIPT.json` rather than GitHub's automatic source archive. Verify the ZIP checksum against `SHA256SUMS` before unpacking. Each release ZIP unpacks directly at the package root (there is no `packages/provenistem/` wrapper inside the ZIP).

**Note on package README wording:** The immutable `README.md` shipped inside the frozen `.32` release ZIP still contains pre-publication wording that describes `.31` as published and `.32` as a maintenance checkpoint. That text is historical and intentionally preserved so the published `.32` package bytes and checksums remain unchanged; the official `.32` release and [final ecosystem handoff](https://github.com/vixttha/Provenistem/issues/97) establish current distribution authority.

## Copy profiles

**Authorization boundary: do not install or upgrade from a review-only source or from the historical project catalog.** The copy procedure below applies only to a separately owner-authorized exact source revision with the matching complete four-file legal bundle (`LICENSE`, `MIT-LICENSE.md`, `PROVENISTEM-LICENSE.md`, `PROVENISTEM-NOTICE.md`) and matching copy inventory. For earlier or different authorized revisions, follow that revision's own inventory and instructions; do not mix revisions or synthesize missing notices. Disposable qualification fixtures are not real adopter installations. Prior MIT rights remain unaffected.

| Profile | Blank files | Included | Choose this when… |
| --- | ---: | --- | --- |
| **Basic** | 25 | Manual records, schemas, guides, templates and four legal files | You want browser/manual Ideas and Features with **no Python required**. Intentionally omits `tools/` and `tests/`. |
| **Tools** | 28 | Basic plus three optional Python helpers (`tools/library.py`, `tools/adopter.py`, `tools/license_guard.py`) | You or a coding agent want optional read-only preflight, record validation, and derived index helpers with Python 3. |
| **Full** | 35 | Tools plus seven starter regression modules (`tests/`) | You are a maintainer verifying an isolated blank copy of the starter package. Adds no record features and is not required for adopting. |

Profile choice remains with the user. Coding agents do not inherently require Tools or Full.

### Fresh install (new permanent branch or clean library root)

Use an explicitly authorized, collision-free destination on a dedicated permanent installation branch (for example, `Provenistem`):

- If the branch is **blank** (an orphan/empty branch created for Provenistem), you may install at the branch root (`HOST_LIBRARY_ROOT`).
- If the branch **inherits product files** (such as `README.md` or `LICENSE`), install into a clean explicit library subdirectory (for example, `provenistem/`) instead of the branch root so inherited host files are never clobbered.

**Basic profile (no Python or shell required):**

1. Verify `provenistem-v0.0.2.32-basic.zip` against `SHA256SUMS` and unpack it to a temporary local folder (`BASIC_PACKAGE_ROOT`).
2. Copy `DISTRIBUTION-MANIFEST.json` and its 24 listed Basic payload files (25 files total, preserving blank record placeholders and all four legal files) into the authorized `HOST_LIBRARY_ROOT`. Never copy managed directories recursively or overwrite existing host files.
3. Read back the destination branch ref/head, the copied manifest paths, and all four legal files against committed content using trusted readback. If exact byte verification is unavailable in your session (for example, browser-only uploads), record the exact-byte check as **unverified** rather than verified.
4. Separately from package readback, create your first linked Idea and Feature records without Python or a terminal:
   - Copy `templates/idea.example.json` into `ideas/records/IDEA-000001.json` (matching the filename to `"id": "IDEA-000001"`) and replace the example title/summary.
   - Copy `templates/feature.example.json` into `features/records/FEAT-000001.json` (matching the filename to `"id": "FEAT-000001"`), replace the example title/summary, and change `"idea_ids": []` to `"idea_ids": ["IDEA-000001"]` (using the exact committed Idea ID).
   - Commit both records on the dedicated branch, reopen them in GitHub, and confirm the Feature's `idea_ids` references the exact committed Idea ID.

**Tools or Full profile (with optional read-only preflight):**

1. Verify `provenistem-v0.0.2.32-tools.zip` (or `full.zip`) against `SHA256SUMS` and unpack it to a separate source directory (`TOOLS_PACKAGE_ROOT`).
2. Run the read-only preflight planner from `TOOLS_PACKAGE_ROOT` (see [Optional preflight](#optional-preflight) below) with the separate `HOST_LIBRARY_ROOT`, explicit `--profile`, and the independently obtained `.32` manifest digest.
3. After reviewing the preview, copy only the manifest-listed payload paths into the authorized `HOST_LIBRARY_ROOT` (the planner never copies files).
4. Read back the destination ref/head, manifest paths, and all four legal files. To validate a host catalog with Python, run `python -B tools/library.py check` against the actual `HOST_LIBRARY_ROOT` (or from the installed helper inside `HOST_LIBRARY_ROOT`); use `--expect-empty` only on a blank starter, never on a populated catalog.

### Existing permanent branch (in-place upgrade or reconciliation)

If the repository already has a Provenistem installation on a permanent branch:

- **Keep the existing permanent branch, host records, IDs, custom indexes/views, schemas, history, and prior rights.** Never reinstall on top of an existing library or create a second permanent branch for an ordinary compatible upgrade.
- Compare the previous authorized upstream package, current host bytes, and the new `.32` package. Run `tools/adopter.py` (from an extracted Tools or Full `.32` package root) against the actual `HOST_LIBRARY_ROOT` to preview `SAME`, `KEEP_HOST`, `REVIEW_LOCAL_DIFFERENCE`, and `CONFLICT_DIRECTORY` entries before applying any authorized update.
- Preserve host-owned records, indexes, context, assessments, and proposals; resolve local licensing or managed-file differences explicitly before writing.
- **Interrupted or changed-head recovery:** Keep the attempted profile and exact source/target revisions in your handoff. Distinguish *previewed*, *partially copied*, and *verified*. If the target branch head changes or an install is interrupted, stop, inspect what actually landed, and re-preview against the current head; never silently fall back to `main` or force-update.

See the [authoritative adoption guide](../packages/provenistem/docs/ADOPTION.md) for exact inventory and no-clobber boundaries.

## Optional preflight

The read-only planner (`tools/adopter.py`) is included only in **Tools** and **Full** (and in a source checkout under `packages/provenistem/`). It is **not** shipped in Basic.

To preview a `basic`, `tools`, or `full` installation against a separate target directory, run from an extracted **Tools** or **Full** `.32` package root (`TOOLS_PACKAGE_ROOT`) with Python 3:

```sh
python -B tools/adopter.py "HOST_LIBRARY_ROOT" --source "." --profile tools --expect-manifest-sha256 "c1a5ce5626d35bac75690944dcd61399c28aa490747bf36bd52334f75d556c84"
```

Replace `"HOST_LIBRARY_ROOT"` with the actual authorized destination directory (separate from the extracted source) and set `--profile` to `basic`, `tools`, or `full` (`--source "."` uses the extracted Tools/Full root; to preview a separate Basic extract, pass its path to `--source`). The planner is **read-only**—it inspects the source manifest and destination and prints planned actions without copying or modifying any files. `NEW_DESTINATION` lists `ADD`; existing paths can be `SAME`, `KEEP_HOST`, `REVIEW_LOCAL_DIFFERENCE`, or `CONFLICT_DIRECTORY`. Exit 1 requires local reconciliation; exit 2 blocks. No action is authorization to overwrite or merge. Host records, indexes, context, assessments and proposals are not migrated by ordinary adoption. Inspect local differences and retain custom schemas; do not run source regressions on populated hosts, and do not relax byte/archive hashes to hide checkout-only line-ending conversion. The [disposable consumer replay](../examples/README.md#clean-consumer-replay) tests profiles separately, not a real host installation.

The four-file legal bundle is unchanged. The .23 through .32 manifest-bound inventories are 25/28/35, not authorization to distribute; .21's historical inventories are 24/27/34. Verify the manifest against an independently trusted exact source digest when available. Earlier .16 inventories remain historical. Preserve exact MIT notice bytes and resolve all local licensing differences before any approved upgrade.

### v0.0.2.23 review candidate — engineering hardening

The following engineering hardening originated in .23 and remains supported. The matching planner checks lexical ancestors and managed file types before reading selected source payloads or host schemas. Stable symlinks, junctions, unsupported reparse points, hard-linked managed files and non-regular managed files are refused. Missing safe destinations retain ADD planning; ordinary leaf directory conflicts and existing host records/indexes retain their existing actions. File comparison uses size-first checks and at most 64 KiB per read; size-mismatched host content is not opened for comparison (the separate namespace check can inspect a bounded host schema). The current core validator limits individual schemas and records to 64 KiB, combined schema/record input to 128 MiB, record entries to 10,000 per section (including placeholders), JSON nesting to 96, and each index to 16 MiB. Both index outputs and prior backups must fit before staging; existing best-effort rollback remains. Local enumeration is incremental, using only the approved narrow scandir import. Manifest limits remain 64 KiB, 8 MiB per payload and 32 MiB selected payload, with exact 25/28/35 profiles. Oversized or unsafe inputs fail rather than being truncated. These are logical byte limits and stable-filesystem preflight, not atomic protection against concurrent changes or exact process-memory guarantees. Historical .22 and .23 planners require matching source manifests. Prior rights, host-owned data and the prohibition on automatic installation remain unchanged. No review candidate authorizes distribution or upgrading a real adopter.

## Branch-first preflight (.24)

Use the authoritative portable [browser procedure](../packages/provenistem/docs/ADOPTION.md#branch-first-browser-adoption-24) or [agent procedure](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#fresh-session-agent-adoption-24). Both preserve the exact source pin, authorized target, no-clobber preview and readback.

## Fresh-session agent adoption (.24)

Start with the [agent quickstart](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#agent-quickstart) and [agent integration](AGENT-INTEGRATION.md). Read the task-specific adoption procedure only when installing or upgrading. For problems see [recovery](../packages/provenistem/docs/ADOPTION.md#recovery). Synthetic qualification does not establish a genuine external witness.

## Legacy catalog branches

Use the [portable legacy conversion route](../packages/provenistem/docs/ADOPTION.md#existing-permanent-branches-legacy-catalog-conversion). Preserve the actual permanent branch and records. Missing manifest or schema is not a version identity; customized indexes are host material, not disposable data.

## Publication preparation

From a clean, exact qualified source checkout, run `python -B audit/prepare_distribution.py --check`. The ordinary validation workflow runs this temporary, local-only rehearsal on Ubuntu and Windows. To retain a locally prepared set, use `python -B audit/prepare_distribution.py --output-dir NEW_DIRECTORY_OUTSIDE_CHECKOUT` with an absent directory under an existing parent. The output contains three ZIP profiles, SHA256SUMS and PREPARATION-RECEIPT.json. Verify each checksum and source commit/tree against the selected source; the receipt is technical evidence, not a signature or distribution authorization. Do not upload artifacts or publish a release without separate exact-revision authorization under the existing license scope. Preserve the four notices in every profile. The basic profile needs no Python to use; the development archive preparer needs Python and Git. Do not publish development audit files, private catalogs or full repository snapshots as the portable package.

## Historical .31 distribution

The earlier [v0.0.2.31 release](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.31) remains historical and is superseded for new installs by [v0.0.2.32](#current-official-32-distribution). Its original Basic, Tools and Full ZIPs, SHA256SUMS, preparation receipt, and migration receipts retain their original `.31` identity; do not mix `.31` and `.32` planners or manifests. See [actual adoption and maintenance evidence](ADOPTION-MAINTENANCE.md) for the historical `.31` released-package migration witnesses and the independently qualified A.R.C.H installation.
