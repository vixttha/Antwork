# Technical reference

For the authoritative checkpoint and production status, see the [product overview](../README.md) and [version history](VERSION-HISTORY.md). Historical evidence remains pinned to its original source. This guide is an orientation layer; the linked product contracts remain authoritative.

## Inventory and interfaces

| Location | Responsibility |
| --- | --- |
| ideas/records/ | Canonical idea JSON |
| features/records/ | Canonical feature JSON |
| ideas/ and features/ schema/v1/ | Record validation definitions |
| INDEX.md in each library | Derived navigation |
| context/ | Optional host-owned Markdown dossiers |
| prioritization/assessments.json | Optional host-owned assessment input |
| capture/proposal.json | Optional host-owned proposal input |
| tools/ | Optional Python helper modules |
| tests/ | Isolated starter regression modules |

[Idea schema](../packages/provenistem/ideas/schema/v1/idea.schema.json) · [Feature schema](../packages/provenistem/features/schema/v1/feature.schema.json) · [Machine-readable portability contract](../packages/provenistem/docs/PORTABILITY-AND-MODULE-CONTRACT.json) · [Lifecycle contract](../packages/provenistem/docs/LIFECYCLE.md).

## Scripting and result contracts

The [agent guide](../packages/provenistem/LIBRARY-AGENT-GUIDE.md) specifies exact action flags, output shapes and exit status. JSON reports are for machine consumers; Markdown reports provide readable equivalents where supported. Valid search including no matches exits 0; catalog/path/freshness errors exit 1; invalid query arguments exit 2. Search pagination includes total_matches, returned, offset, limit, has_more and next_offset. Reuse basis.digest and query_digest.digest with --expect-basis and --expect-query on subsequent offsets; keep the original query unchanged. Compare requires explicit before and after roots; its later pages require both basis digests and comparison-request binding. Do not substitute search bindings for compare bindings.

## Historical observations (history)

Use `history` with 2–32 repeated `--snapshot` JSON descriptors. Each requires `root`; optional fields are `label`, `source_sha`, `source_time`, `source_ref` and Boolean `gap_before` (not true on the first descriptor). Roots are relative to the current working directory unless absolute. Source labels and timestamps are caller claims; sequence order is supplied, not derived. The first observation is a baseline; `--include-initial` includes its rows. `--id IDEA-000001` selects exact idea identity and includes a presence vector. `--details` and `--context-excerpts` control bounded disclosure (excerpts require details). No network, Git, model, or writes.

The v1 report provides `sequence`, `sequence_digest`, `adjacent_pairs`, `request`, `request_digest`, `summary`, `selection`, `pagination`, `results`, `diagnostics`, and `authority`. For later pages keep the same normalized request and ordered descriptors; pass `--offset` from `pagination.next_offset`, `--expect-sequence` from `sequence_digest.digest` and `--expect-history` from `request_digest.digest`. Default page limit 100, maximum 500. Changing the sequence or request requires restarting. Valid results, including empty results, exit 0; input/schema/resource/freshness errors exit 1; usage/descriptor errors exit 2. Logical resource bounds (including 32 observations and a 4 MiB encoded report) are not peak-memory, time or confidentiality guarantees; the OS may impose lower argument limits. See the [exact history contract](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#historical-decision-intelligence-and-idea-evolution-optional) and the [three-observation example](../examples/README.md#historical-observations).

## Integrity and concurrency

Records, schemas, optional dossiers and fingerprints are validated in stable trusted roots. Derived indexes are not canonical; check is read-only and build changes only derived indexes with authorization. Missing, unknown and inapplicable states differ. Digests do not authenticate Git labels or evidence. Symlink checks are preflights, not atomic isolation; concurrent writers or hostile inputs are not supported as a guarantee. No secret scanning or bounded total memory promise. Avoid elevated privileges and concurrent modifications; recheck exact content before any authorized edit. [Package guide](../packages/provenistem/README.md).

## Current command inventory

The 12 actions are check, build, reconcile, relationships, prioritize, capture, search, compare, history, traceability, record-page and project-map. The last three provide recorded Feature traceability, readable record pages, and a complete bounded offline project map. See the matching [agent guide](../packages/provenistem/LIBRARY-AGENT-GUIDE.md) for exact flags and limits. `--expect-empty` is only valid for check. Long option abbreviations are refused. Requested search, comparison and history excerpts appear as escaped prose in Markdown and remain in the structured result.
