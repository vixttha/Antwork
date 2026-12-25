# Getting started

For the authoritative checkpoint and production status, see the [product overview](../README.md) and [version history](VERSION-HISTORY.md). Historical evidence remains pinned to its original source. This guide is an orientation layer; the linked product contracts remain authoritative.

## Browser-only route

Open the [project ideas](https://github.com/vixttha/Provenistem/blob/Provenistem/catalog/ideas/INDEX.md) and [feature index](https://github.com/vixttha/Provenistem/blob/Provenistem/catalog/features/INDEX.md), which list plain-text IDs. Open [FEAT-000023](https://github.com/vixttha/Provenistem/blob/Provenistem/catalog/features/records/FEAT-000023.json) and follow its `idea_ids` value to [IDEA-000018](https://github.com/vixttha/Provenistem/blob/Provenistem/catalog/ideas/records/IDEA-000018.json), the originating idea. For other IDs, open the corresponding JSON file in the catalog's `ideas/records/` or `features/records/` directory; feature records list originating ideas in `idea_ids`. Success: identify a recorded idea and linked feature, with their lifecycle and implementation states. No local installation is needed. The project catalog retains the older embedded starter; the exact .29 current helper independently checked a disposable copy on both public operating systems ([evidence](https://github.com/vixttha/Provenistem/actions/runs/48213596431)). No automatic migration or release claim follows.

## Optional local route

For installing or upgrading Provenistem in a project, start at the **[canonical v0.0.2.32 adoption guide](ADOPTION.md#current-official-32-distribution)** (official release [`v0.0.2.32`](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.32), exact source `9e0308b01b1276869eeb3021b748da3677ff4ce5`, manifest SHA-256 `c1a5ce5626d35bac75690944dcd61399c28aa490747bf36bd52334f75d556c84`). Existing compatible installations keep their branch and data; earlier source pins remain historical.

Choose the local path that matches what you downloaded:

- **Install from an official `.32` release ZIP:** Each release ZIP unpacks directly at the package root (there is no `packages/provenistem/` subdirectory). **Basic** has no `tools/` directory and needs no Python. If you unpacked **Tools** or **Full** and want to validate the blank starter with Python 3 (Python 3.12 is the ordinary CI version), run directly from the unpacked package root:

```sh
python -B tools/library.py check --expect-empty
```

- **Inspect a source checkout (maintainers/developers):** Starting from the repository root of the exact authorized checkout (`9e0308b01b1276869eeb3021b748da3677ff4ce5`), change into the package directory first:

```sh
cd packages/provenistem
python -B tools/library.py check --expect-empty
```

Expected exit 0 for the blank starter. Use plain `python -B tools/library.py check` for populated roots; never delete host records to make the empty check pass. To explore a fictional catalog, follow the [isolated walkthrough](../examples/README.md).

## Branch-first browser adoption (.24)

Start with the **[canonical v0.0.2.32 adoption guide](ADOPTION.md#current-official-32-distribution)** to select the right `.32` profile and verify the release asset. The deeper branch-first procedure introduced in `.24` is maintained in the portable [adoption guide](../packages/provenistem/docs/ADOPTION.md#branch-first-browser-adoption-24), [human quickstart](../packages/provenistem/README.md#human-quickstart), and [agent quickstart](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#agent-quickstart). Basic needs no Python. Existing synthetic evidence is not a genuine browser-user adoption witness.
