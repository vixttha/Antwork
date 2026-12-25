# Project workspaces and handoff

[Back to README](../../../README.md) · [Version history](CHANGELOG.md)

## Six independent installed tools

The BNAI tools improve development, not the Minecraft runtime. This is a point-in-time inventory observed December 25, 2026, at development-branch preparation, before creating this branch. The live branch links are for navigation; pins describe what was observed, not an assertion of freshness after the next write.

| Tool / branch | Responsibility | Observed revision and limit |
| --- | --- | --- |
| [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) | Ideas, features and requirement decisions | [c061811](https://github.com/vixttha/Antwork/tree/c0618111fc0e05fa261a0309b76c55953baca278); Native planning matrix added for proposed MIC; implementation acceptance tests not run. |
| [A.R.C.H](https://github.com/vixttha/Antwork/tree/A.R.C.H) | Branch inventory, lifecycle and continuity | [5e10b9c](https://github.com/vixttha/Antwork/tree/5e10b9cc9980b48a68acdafad35b0fcaa6a640e1); Use canonical branch; refresh after tool updates and new development branch. |
| [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) | Source evidence and verified lookups | [9a70fd2](https://github.com/vixttha/Antwork/tree/9a70fd2191e445faa5181dc4ef4b0c09870d3f8a); v0.0.3 evidence plan prepared; no new executed archive claimed. Use exact source SHA. |
| [Code-Stack](https://github.com/vixttha/Antwork/tree/Code-Stack) | Technology decisions and stack inventory | [141863f](https://github.com/vixttha/Antwork/tree/141863fca1c141e8cedfb12dec6364411b623b7e); Java/Shell/Batch approved, Kotlin deferred; planning baseline review passed; no dependency changes. |
| [Lydite-Test-Vault](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) | Test catalog and receipts | [b5c2c13](https://github.com/vixttha/Antwork/tree/b5c2c13deea458c2dd2d830433bffa1ed40800e0); v0.0.4 installed; proposed MIC case catalog validated, execution not claimed. |
| [readme-hq](https://github.com/vixttha/Antwork/tree/readme-hq) | README authoring, draft history and proof | [559b13b](https://github.com/vixttha/Antwork/tree/559b13b2888a2274b3fbcebadca7b5c5bc22033b); Owner-authorized unpublished v0.0.7.9 preview; documentation v0.0.1 approved for development branch only; package remains unpublished. |

The archived collision recovery refs, one-time installation/observation branches and other temporary work are not installed tool entries. Retired products are not active dependencies. Source tags and individual tool versions are independent from the product version and documentation version.

## Read the correct authority

- Understand the product scope: pin the [foundation source](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d) and use the checked-in [architecture index](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/architecture/INDEX.md). The homepage on main was a placeholder at this snapshot; main is not the verified .2 foundation branch.
- Continue development: identify the current builder, inspect A.R.C.H. and the actual remote ref before editing. [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) holds requirements and decisions, [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) holds revision-bound implementation citations. No tool grants permissions just because it is installed.
- For tests, use [Lydite](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) to catalog cases; native receipts bind to their checkout, so generic sample results cannot certify separate product code.
- For technology, follow [Code Stack](https://github.com/vixttha/Antwork/tree/Code-Stack); agent preferences do not override approved language choices.
- For documentation, first read [README HQ agent entry](https://github.com/vixttha/Antwork/blob/readme-hq/AGENTS.md) and the [preview receipt](https://github.com/vixttha/Antwork/blob/readme-hq/INSTALLATION-PREVIEW.json). The owner authorized this exact preview only; it is not a published README HQ release or blanket reuse license.

Owner approves scope, architecture, merges and releases; the builder implements; a reviewer verifies exact evidence without interrupting active work. The single-agent review loop is Head → Worker → Validate → Internal Auditor → Head. Read-only automation can inspect and report; scoped write authorization is separate. A branch listing does not establish write access. Preserve history, including retired refs; do not delete branches as cleanup. Issue and PR routes are available through [GitHub Issues](https://github.com/vixttha/Antwork/issues) and [Pull Requests](https://github.com/vixttha/Antwork/pulls). Repository description/topics or website settings have not been edited; any metadata proposal needs separate review. No wiki, discussions or documentation-site availability is asserted.
