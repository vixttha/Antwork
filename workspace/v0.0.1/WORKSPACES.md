# Project workspaces and handoff

[Back to README](README.md) · [Version history](CHANGELOG.md)

## Six independent installed tools

The BNAI tools improve development, not the Minecraft runtime. This is a point-in-time inventory observed December 25, 2026, before writing the Unified Master draft. The live branch links are for navigation; pins describe what was observed, not an assertion of freshness after the next write.

| Tool / branch | Responsibility | Observed revision and limit |
| --- | --- | --- |
| [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) | Ideas, features and requirement decisions | [a601151](https://github.com/vixttha/Antwork/tree/a601151d2e93c7303e79ddb1ce68bbe233f0c1d8); Use catalog branch; candidate evidence may predate integrated merge. |
| [A.R.C.H](https://github.com/vixttha/Antwork/tree/A.R.C.H) | Branch inventory, lifecycle and continuity | [d5c9f73](https://github.com/vixttha/Antwork/tree/d5c9f739789c9f1107a9018e3ae6a947017a5eae); Use canonical branch; observations can become stale after tool writes. |
| [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) | Source evidence and verified lookups | [b8fe71e](https://github.com/vixttha/Antwork/tree/b8fe71e2c2a3cc230274331dd1622c18b7849e9a); Use exact version and source SHA, not just candidate label. |
| [Code-Stack](https://github.com/vixttha/Antwork/tree/Code-Stack) | Technology decisions and stack inventory | [81bd29e](https://github.com/vixttha/Antwork/tree/81bd29e9a76ff0a94abe9b8e5e1b28fb01fb99bd); Java/Shell/Batch approved, Kotlin deferred; refresh when source changes. |
| [Lydite-Test-Vault](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) | Test catalog and receipts | [7cb8325](https://github.com/vixttha/Antwork/tree/7cb832534376429886f4255870d523a8a1542c61); v0.0.4 package sample checks passed; project-specific catalog not populated. |
| [readme-hq](https://github.com/vixttha/Antwork/tree/readme-hq) | README authoring, draft history and proof | [aaf8297](https://github.com/vixttha/Antwork/tree/aaf8297f087f1922cbdc216f5bfeabed93fe8407); Owner-authorized unpublished v0.0.7.9 preview; this draft is independent of package publication. |

The archived collision recovery refs, one-time installation/observation branches and other temporary work are not installed tool entries. Retired products are not active dependencies. Source tags and individual tool versions are independent from the product version and documentation version.

## Read the correct authority

- Understand the product scope: pin the [foundation source](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d) and use the checked-in [architecture index](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/architecture/INDEX.md). The homepage on main was a placeholder at this snapshot; main is not the verified .2 foundation branch.
- Continue development: identify the current builder, inspect A.R.C.H. and the actual remote ref before editing. [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) holds requirements and decisions, [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) holds revision-bound implementation citations. No tool grants permissions just because it is installed.
- For tests, use [Lydite](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) to catalog cases; native receipts bind to their checkout, so generic sample results cannot certify separate product code.
- For technology, follow [Code Stack](https://github.com/vixttha/Antwork/tree/Code-Stack); agent preferences do not override approved language choices.
- For documentation, first read [README HQ agent entry](https://github.com/vixttha/Antwork/blob/readme-hq/AGENTS.md) and the [preview receipt](https://github.com/vixttha/Antwork/blob/readme-hq/INSTALLATION-PREVIEW.json). The owner authorized this exact preview only; it is not a published README HQ release or blanket reuse license.

Owner approves scope, architecture, merges and releases; the builder implements; a reviewer verifies exact evidence without interrupting active work. The single-agent review loop is Head → Worker → Validate → Internal Auditor → Head. Read-only automation can inspect and report; scoped write authorization is separate. A branch listing does not establish write access. Preserve history, including retired refs; do not delete branches as cleanup. Issue and PR routes are available through [GitHub Issues](https://github.com/vixttha/Antwork/issues) and [Pull Requests](https://github.com/vixttha/Antwork/pulls). Repository description/topics or website settings have not been edited; any metadata proposal needs separate review. No wiki, discussions or documentation-site availability is asserted.
