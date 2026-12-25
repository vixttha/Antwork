# Synthetic catalog walkthrough

This fixture demonstrates one continuous fictional example. It contains no actual host records or private discussion. The before root contains the idea; the after root contains that idea plus the proposed feature and a rationale dossier. A synthetic capture refinement is pending, and a synthetic assessment is draft. Neither represents an approved decision. The sample source files are [idea](fixtures/idea.json) and [feature](fixtures/feature.json). The helper builds disposable roots from the exact pinned starter; no actual host is modified.

## Run the ordinary walkthrough

From the repository root containing this documentation, with Python 3 and the matching accepted product package, run:

```sh
python -B examples/check_walkthrough.py packages/provenistem
```

The checker validates the blank starter; copies it twice into a temporary directory; adds only synthetic records and a dossier; builds derived indexes in those disposable roots; checks both roots; obtains current catalog basis; creates a draft assessment and pending capture proposal; runs read-only relationship, prioritize, capture, search and comparison actions, plus the historical sequence below. All temporary copies are removed on exit. It checks JSON reports, expected search identities and counts, and hashes each input tree before and after the read-only actions. No external model, real host, or product write is involved.

## Expected results

| Action | Expected observation |
| --- | --- |
| check --expect-empty | Blank pinned starter exits 0 |
| build / check --context | Synthetic inputs and derived views validate |
| relationships --id IDEA-000001 --format json | Report contains the associated FEAT-000001 |
| prioritize --basis | Actual digest, not a placeholder |
| prioritize --format json | Draft assessment remains advisory |
| capture --format json | Current pending contextual refinement; no application |
| search --term offline --limit 1 --format json | First of two matches, next offset 1 |
| search with both expected digests and next offset | Second distinct match; no more pages |
| compare --before-root BEFORE --after-root AFTER --format json | Added feature and associated relationship effects |

For manual browsing, follow the fixture IDs and compare the two stated states. This is not mechanical fingerprint or pagination verification. The actual optional commands and formats are documented in the [pinned agent guide](../packages/provenistem/LIBRARY-AGENT-GUIDE.md). Reported success from the walkthrough is separate from product acceptance. Do not run the full product regression suite on a populated host.

## Historical observations

The same synthetic idea is copied into three separate prepared catalogs. A fictional recorded decision A is present in observation 1, decision B in observation 2, and the exact decision A in observation 3. This does not claim a real decision or deliberate restoration. The checker validates all three roots, then passes JSON descriptors through a subprocess argument list to avoid platform-specific shell quoting.

| Observation | Recorded reason |
| --- | --- |
| 1 | Synthetic decision A |
| 2 | Synthetic decision B |
| 3 | Synthetic decision A |

The checker runs history with exact idea ID, initial baseline, details and a page limit of 2. It expects the first transition to show a decision change, then retrieves the last row using both sequence and request digests. It asserts exact decision recurrence, the three-element presence vector and unchanged input bytes. No Git history is fetched. This is an illustrative input/output contract; the actual execution logs establish the result.

```text
history --snapshot <JSON descriptor A>
        --snapshot <JSON descriptor B>
        --snapshot <JSON descriptor A again>
        --id IDEA-000001 --include-initial
        --details --limit 2 --format json
```

The text above is a schematic argument layout, not a copyable shell command. Run the documented Python walkthrough for a portable, disposable execution. For the next page reuse the same descriptors and options, with the returned next offset, sequence digest and request digest. The exact [history guide](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#historical-decision-intelligence-and-idea-evolution-optional) defines all options.

## Clean consumer replay

From the repository root with Python 3 and the matching accepted product package:

```sh
python -B examples/check_adoption.py packages/provenistem
```

The disposable test copies the manifest-listed Basic, Tools and Full inventories plus the manifest itself independently of planner output, checks 25/28/35 files for the matching .25 manifest-bound candidate (the historical .22 has the same counts) (historical .21 inventories were 24/27/34; .16 inventories were 23/26/33) and byte identity, validates the optional-tool copies, and checks that planning an upgrade with a synthetic local document, record and index preserves every byte. Expected: three profile success markers and clean consumer adoption passed. This is ordinary synthetic validation, not permission to install into a real host.

The existing independent consumer replay is unchanged. The separate historical verifier reconstructs exact .22 bytes, exercises both directions of .22/.23 planner mismatch and preserves populated-host records, indexes, legal notices and custom documentation in disposable fixtures only.

## Branch-first adoption rehearsal (.24)

From the repository root run `python -B examples/check_branch_adoption.py --source packages/provenistem`. The development-only standard-library fixture runs twelve scenario groups, F01–F12, using disposable Git repositories and exact source bytes. It covers three profiles, first linked records, host preservation, missing/stale/ambiguous refs, wrong pins, authority, collisions, unsafe paths, interruption and discovery/byte-integrity claims. It neither installs a real adopter nor stands in for a fresh human browser or fresh agent session. Retain actual runner receipts and separate genuine workflow evidence.

Both scripts are import-safe and run in ordinary Ubuntu/Windows CI. The synthetic adoption replay pins the digest of its input fixture; this is not independent source authentication or a genuine human/agent adoption witness.

## Routine .28 usability exercise

Use the portable [human quickstart](../packages/provenistem/README.md#human-quickstart) and [agent quickstart](../packages/provenistem/LIBRARY-AGENT-GUIDE.md#agent-quickstart). The existing branch-first rehearsal verifies a pinned Basic copy, guarded preview/readback, manually constructed first Idea/Feature and indexes, and optional read-only validation. It is a synthetic filesystem/Git exercise, not an observed human browser session or an independent fresh-session AI adoption. The command-help and quickstart bounds checks run in the existing portable regression suite. Advanced operations remain in the same agent guide; use only the section needed for the task.
