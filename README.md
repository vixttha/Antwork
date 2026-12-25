# Provenistem

**Keep your project's ideas, features and decisions together — across development sessions.**

Provenistem is a standalone, repository-native Ideas & Features tracker for humans and coding agents. It preserves the reasoning behind a project, connects ideas to implemented features, and makes recorded progress easy to recover. Records belong to your project, not an AI service.

**Product checkpoint: v0.0.2.32 — Adoption & Maintenance** · [Maintenance acceptance](https://github.com/vixttha/Provenistem/issues/93) · [Official stable distribution v0.0.2.32](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.32) · [Stable .30 predecessor](https://github.com/vixttha/Provenistem/tree/5648ecf1581e5257f5dd862cd54b582239cea64e) · [Qualified .29 predecessor](https://github.com/vixttha/Provenistem/tree/52791f795f006661749ca348c0aa27d2808d6498) · [Published releases](https://github.com/vixttha/Provenistem/releases)

The .30 homepage refresh remains archived as README v0.0.6. The .31 release remains historical; .32 is now the latest official stable distribution and maintained product. Active feature development is retired, not the product. The exact published package and snapshot remain immutable; this post-publication documentation records the actual release and ecosystem handoff. No .33 or speculative feature work is planned. [Final handoff and acceptance](https://github.com/vixttha/Provenistem/issues/97).

[Browse a real example](#try-it-without-installing) · [Adopt in your project](#adopt-provenistem) · [For agents](#for-coding-agents) · [Verification](#engineering-assurance) · [BNAI branch tools](#bnai-branch-tools)

## Choose your starting point

| I want to… | Start here |
| --- | --- |
| Understand the project's ideas and features | [Project catalog](https://github.com/vixttha/Provenistem/blob/7575fca1ffd5767a420e4a8679fbd2e0e93d3f2c/catalog/README.md) |
| Record my own ideas and features | [Human quickstart](packages/provenistem/README.md#human-quickstart) |
| Install or upgrade a dedicated library | [Adoption](docs/ADOPTION.md) |
| Give a coding agent durable project context | [Agent quickstart](packages/provenistem/LIBRARY-AGENT-GUIDE.md#agent-quickstart) |
| Explore commands, formats or evidence | [Documentation](docs/README.md) |

## What it does

| Capability | Practical result |
| --- | --- |
| Ideas and features | Record possibilities, decisions, implementation and testing states using stable IDs. |
| Context and relationships | Preserve rationale, optional dossiers, evidence references and declared connections. |
| Search and navigation | Find records with filters, read record pages, inspect traceability and derived maps. |
| Priorities and capture | Review explicit assessments and preflight proposals before authorized edits. |
| Comparison and history | Compare catalogs and trace recorded changes through 2–32 explicitly prepared, ordered observations of one logical catalog. |
| Adoption | Preview an exact package inventory and local conflicts without modifying host records. |

Manual use needs no Python, AI provider or other BNAI product. Optional standard-library Python helpers validate records, regenerate derived indexes and produce read-only reports. Provenistem does not schedule tasks, grant approvals, authenticate evidence, automatically traverse Git history or release software. [Full capabilities](docs/CAPABILITIES.md) · [Locked scope](packages/provenistem/docs/PRODUCT-SCOPE-LOCK.md)

## How it works

```mermaid
flowchart LR
    H[Humans and coding agents] --> I[Idea records]
    H --> F[Feature records]
    F -->|originating idea IDs| I
    I --> V[Derived indexes and reports]
    F --> V
```

Ideas and Features are canonical JSON records. Features may link to originating Ideas, Ideas may link to related Ideas, and optional context belongs to the host. Indexes and reports are derived, not independent proof or approval. [Architecture](docs/ARCHITECTURE.md)

## Try it without installing

**[Open a real recorded feature: FEAT-000023](https://github.com/vixttha/Provenistem/blob/7575fca1ffd5767a420e4a8679fbd2e0e93d3f2c/catalog/features/records/FEAT-000023.json)** — Historical decision intelligence and idea evolution.

1. Inspect its recorded implementation status, testing and evidence references.
2. Follow its `idea_ids` value to [IDEA-000018](https://github.com/vixttha/Provenistem/blob/7575fca1ffd5767a420e4a8679fbd2e0e93d3f2c/catalog/ideas/records/IDEA-000018.json), Idea decision history.
3. Compare the originating idea's recorded state with the feature's recorded state. They are separate records; a feature's tested state does not automatically change an idea or establish release status.

**Your first result:** identify why a feature exists and where its recorded implementation evidence lives. No installation required. [Browse ideas](https://github.com/vixttha/Provenistem/blob/7575fca1ffd5767a420e4a8679fbd2e0e93d3f2c/catalog/ideas/INDEX.md) · [Browse features](https://github.com/vixttha/Provenistem/blob/7575fca1ffd5767a420e4a8679fbd2e0e93d3f2c/catalog/features/INDEX.md)

The canonical project catalog contains historical data and an older workspace package, not the current blank distribution. To validate the accepted blank starter in an authorized isolated checkout of the exact authorized source identified by [Issue #91](https://github.com/vixttha/Provenistem/issues/91), use Python 3.12 (the ordinary CI version), starting from the repository root:

```sh
cd packages/provenistem
python -B tools/library.py check --expect-empty
```

Expected exit code: 0. For a populated library use plain `check`, never remove records to make the empty check pass. [Getting started](docs/GETTING-STARTED.md) · [Synthetic walkthrough](examples/README.md)

## Adopt Provenistem

For linked ideas and features, [host-managed installations](HOST-PROFILES.md) support a dedicated branch, the current default branch or an offline project folder.

Start with the **[canonical v0.0.2.32 adoption guide](docs/ADOPTION.md#current-official-32-distribution)** for both human and coding-agent installs. Obtain the [official v0.0.2.32 release](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.32) (exact source `9e0308b01b1276869eeb3021b748da3677ff4ce5`, manifest SHA-256 `c1a5ce5626d35bac75690944dcd61399c28aa490747bf36bd52334f75d556c84`), verify its published `SHA256SUMS` and `PREPARATION-RECEIPT.json`, and choose one profile:

| Profile | Files | Recommended for |
| --- | ---: | --- |
| **Basic** | 25 | Browser/manual Ideas and Features with **no Python required** (intentionally omits `tools/`) |
| **Tools** | 28 | Humans or coding agents who want the optional Python planner, validator and index helpers |
| **Full** | 35 | Maintainers verifying the isolated starter package with its 7 regression modules (not more record features and not required for adopting) |

Profile choice remains with the user; coding agents do not inherently require Tools or Full. The [current source package](packages/provenistem/README.md) and [manifest](packages/provenistem/DISTRIBUTION-MANIFEST.json) match the published `.32` release assets. Pre-publication wording inside the frozen `.32` package README is historical; the official `.32` release and owner authorization receipt establish current distribution authority.

- **Fresh install:** Place the verified package in an authorized blank dedicated permanent branch (for example, `Provenistem`), or in a clean explicit library subdirectory if the branch inherits host files such as `README.md` or `LICENSE`. Basic needs no shell command or Python; optional read-only preflight (`tools/adopter.py`) runs only from an extracted Tools or Full package root.
- **Existing permanent branch:** Keep the existing branch, host records, IDs, custom indexes, history and four legal files intact; compare and reconcile instead of reinstalling on top of it.

Never mix planners and manifests across versions, and do not use the historical project catalog as a blank distribution. [Canonical v0.0.2.32 install & upgrade guide](docs/ADOPTION.md#current-official-32-distribution) · [Try it without installing](#try-it-without-installing) · [Legacy catalog conversion](packages/provenistem/docs/ADOPTION.md#existing-permanent-branches-legacy-catalog-conversion) · [Upgrade and recovery](packages/provenistem/docs/ADOPTION.md#when-to-keep-a-pin-or-upgrade)

## For coding agents

Read the [agent quickstart](packages/provenistem/LIBRARY-AGENT-GUIDE.md#agent-quickstart), resolve the actual host branch and exact revision, and inspect applicable host instructions. Reuse existing IDs and declared relationships; separate recorded decisions, proposals and verified evidence. Perform only authorized changes, validate affected records and regenerate indexes only within scope. Agent discovery is read-only; it is not authority to write or install.

[Integration and historical context](docs/AGENT-INTEGRATION.md) · [Technical reference](docs/TECHNICAL-REFERENCE.md)

## Engineering assurance

The accepted .29 predecessor passed ordinary free GitHub-hosted Ubuntu and Windows qualification. These historical receipts remain exact .29 evidence; see [PR #90](https://github.com/vixttha/Provenistem/pull/90) for .30 qualification and [Issue #91](https://github.com/vixttha/Provenistem/issues/91) for .31 qualification.

| Check | Observed evidence |
| --- | --- |
| Portable package | [Production CI](https://github.com/vixttha/Provenistem/actions/runs/48215661241): 373 inherited methods in original and copied starter per OS (Ubuntu 4 skips, Windows 1), 23 lifecycle tests, 11 populated-adopter tests and 12 branch-first rehearsals |
| Engineering laws | [Production contract](https://github.com/vixttha/Provenistem/actions/runs/48215661242) |
| Historical upgrades and host preservation | [Production compatibility replay](https://github.com/vixttha/Provenistem/actions/runs/48215661241) |
| Independent evidence-map replay | [Veraphify](https://github.com/vixttha/Provenistem/actions/runs/48215973415) |

These exact historical source and synthetic fixture results remain distinct from [real ecosystem adoption receipts](docs/ADOPTION-MAINTENANCE.md). The latter are owner-authorized, not independent third-party human adoption, universal compatibility or live branch-protection certification. Upgrade execution and local conflict resolution remain host-controlled. [Assurance and limits](docs/ENGINEERING-ASSURANCE.md) · [Final completion record](https://github.com/vixttha/Provenistem/issues/87#issuecomment-7538658277)

## Publication preparation

The development-only [archive preparer](audit/prepare_distribution.py) builds exact Basic, Tools and Full ZIPs from a verified checkout and reads back every member. Run `python -B audit/prepare_distribution.py --check` for a disposable rehearsal; the [publication guide](docs/ADOPTION.md#publication-preparation) explains local output and separate authorization. A successful rehearsal is not a release. The [actual .31 release workflow](https://github.com/vixttha/Provenistem/actions/runs/48230847142) separately verified uploaded assets and published the exact authorized revision.

## Documentation and maintenance

| Guide | Purpose |
| --- | --- |
| [Getting started](docs/GETTING-STARTED.md) | First result and reader routes |
| [Adoption](docs/ADOPTION.md) | Install, upgrade, preserve data |
| [Architecture](docs/ARCHITECTURE.md) · [Capabilities](docs/CAPABILITIES.md) | Model, scope and supported operations |
| [Agent integration](docs/AGENT-INTEGRATION.md) · [Technical reference](docs/TECHNICAL-REFERENCE.md) | Agent routes, commands and formats |
| [Engineering assurance](docs/ENGINEERING-ASSURANCE.md) · [Development](docs/DEVELOPMENT.md) | Qualification and maintenance |
| [Adoption and maintenance evidence](docs/ADOPTION-MAINTENANCE.md) | Published .31, actual host upgrades, remaining limits |

The .32 checkpoint retires active feature development and continues maintenance mode. [Final handoff](https://github.com/vixttha/Provenistem/issues/97): reproduced defects, security, compatibility, necessary documentation and genuine adopter needs. [Version history](docs/VERSION-HISTORY.md) · [Issue reporting](https://github.com/vixttha/Provenistem/issues). Include the exact revision, platform, command and redacted diagnostics; keep sensitive records private. Future ideas are not shipped capabilities.

### Licensing and ecosystem

See [PolyForm Strict](LICENSE), [preserved MIT notice](MIT-LICENSE.md) and [scope and supplemental permission](PROVENISTEM-NOTICE.md). Preserve historical grants and use only separately authorized exact distributions. No mandatory companion tools or provider; the [six architectural laws](ENGINEERING-LAWS.md) preserve independence and owner authority.

## BNAI branch tools

Provenistem is developed using [Branch-Native Agent Infrastructure](https://github.com/vixttha/BNAI-Branch-native-agent-infrastructure): persistent project-local workspaces with independent responsibilities. One agent uses relevant branches within the same Head → Worker → Validate → Internal Auditor → Head workflow. These workspaces are not dependencies of the portable product.

| Tool / permanent branch | Responsibility | Lifecycle |
| --- | --- | --- |
| [Provenistem](https://github.com/vixttha/Provenistem/tree/Provenistem) | Canonical ideas, features and decision context; older embedded starter is historical. | Active |
| [README HQ](https://github.com/vixttha/Provenistem/tree/readme-hq) | Permanent authoring workspace, README versions and technique combinations; current upstream guidance, standalone package not installed. | Active |
| [Veraphify](https://github.com/vixttha/Provenistem/tree/Veraphify) | Revision-bound implementation, documentation and test maps; .29 replay verified. | Active |
| [Schedule HQ](https://github.com/vixttha/Provenistem/tree/Schedule-HQ) | Preserved v0.0.0.3 scheduled-work template; disabled, no live task execution asserted. | Legacy |
| [Version Issues Hub](https://github.com/vixttha/Provenistem/tree/Version-Issues-Hub) | Historical issue-version checkpoints and handoffs; permanently retired; do not use or adopt. | Retired |

For documentation work, consult the canonical catalog for actual capabilities, README HQ for design and archives, Veraphify for pinned evidence, and the legacy Schedule HQ and retired VIB records only when relevant to historical context. Do not activate legacy tools or treat their presence as proof of execution. Resolve each actual branch to an exact revision before relying on it; preserve independent versions, authority and history. Use [branch and version history](docs/VERSION-HISTORY.md) for lifecycle evidence. [Master README design](https://github.com/vixttha/Provenistem/blob/readme-hq/versions/v0.0.6/TECHNIQUES.md).

## Agent capability discovery — v1

<!-- agent-capability:v1
{"schema_version":1,"id":"provenistem","branch":"Provenistem","entrypoint":"README.md","scope":"Ideas and features; owner decisions and progress","required_ecosystem_tools":[],"authority":"owner","discovery":"read-only","versioning":"independent"}
-->

Resolve the named branch to a full commit, then read its entrypoint there. The canonical branch root points to the historical project catalog and matching accepted portable source; its embedded older starter is not the current distribution. A package-relative marker is not a declaration about the enclosing host's branches. Missing or contradictory metadata remains unverified. Read-only discovery grants no execution, write, installation, integration or release authority. Use [agent integration](docs/AGENT-INTEGRATION.md) for details.
