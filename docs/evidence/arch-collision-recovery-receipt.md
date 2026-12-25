# A.R.C.H reserved-branch repair receipt — 2026-12-25

Scope: owner-directed, one-time additive GitHub repository maintenance in vixttha/Antwork (provider ID 1510973597); not a native A.R.C.H generation migration, installation operation, or live observation receipt. The owner repeatedly requested establishing and executing authorized collision recovery. Existing native installation collision refusal is unchanged. No fabricated verifier, force update, deletion, or scheduled operation.

## Executed procedure and evidence
1. Pinned the original distribution at 9e66bba87b17c284b44f2db30aa2d86e43bf8ac9 and bootstrap at ae859cf9ef76963b22ae53563afb0939b072c008; both reconciled to their original common parent. Verified 22 bootstrap tree blobs against GitHub and 15 package paths against the distribution. Native package digest e0e336c5a456b28f4771d0e68b0fb0fa23a4c2167cbafcd8ce428e121a4fc8ba.
2. Reused the bootstrap tree; native generate_views regenerated just four derived projection files against actual distribution parent. Preserved 18 blobs byte-for-byte (15 package + three canonical records). All three canonical records are unchanged; repository and workspace identities, manual mode, no-provider-write and no-deletion policy unchanged. Projection generation used existing bootstrap generation timestamp so no observation freshness is invented.
3. Created candidate tree 974569b7032d9a06003408322dbdcc13e94414d4 and single-parent commit 94320571ef6dc06978f4eb675dbd5b23448d90d9. Read back candidate exact parent/tree/blob inventory and four native-generated view bytes. Retained A.R.C.H-canonical at original bootstrap and created arch-preserved/distribution-9e66bba at the old distribution. Verified all other branch refs unchanged.
4. Re-read full inventory and applied a non-force expected-old-head update to A.R.C.H. Connector returned success. Live re-read confirmed exact new canonical head and preserved archive/boot heads; main and development branches unchanged. No old commits deleted.
5. Reconstructed all ten observed branch commit objects from actual GitHub metadata, independently matched each commit SHA, constructed actual candidate tree in a detached bare SHA-1 store and matched its tree SHA. Marked noncanonical tips shallow to avoid claiming complete history. Native discover_installation returned manifest_found; native verify_consumer returned verified, package integrity verified, both Library and Workspace valid. The read-only native check is on exact mirrored data rather than a live provider publishing operation. Live ref readback is independently evidenced by GitHub connector.

## Observed result

| Item | Result |
|---|---|
| Canonical branch | A.R.C.H @ 94320571ef6dc06978f4eb675dbd5b23448d90d9 |
| Prior distribution retained | parent and arch-preserved/distribution-9e66bba @ 9e66bba87b17c284b44f2db30aa2d86e43bf8ac9 |
| Original bootstrap retained | A.R.C.H-canonical @ ae859cf9ef76963b22ae53563afb0939b072c008 |
| Native install verification | verified |
| Library / Workspace integrity | valid / valid |
| Observations | none; coverage unavailable, freshness unavailable |
| Native observation_required | true |
| Live provider verification by native helper | false (expected: read-only isolated verifier) |
| External GitHub API live ref readback | confirmed |
| Main | unchanged at 0a92c26b647db83bc7d9739eca50c62f67354451 |

The specific reserved-branch collision is repaired. Native operational reconciliation is not finished: a genuine manual observation requires a trusted externally authenticated exact-request Operator verifier. The GitHub connector's visible inventory is primary read evidence but does not by itself provide that verifier or an observation publication receipt. Do not use a self-authorizing callback, synthesize an observation, or bypass the receipt protocol. No branch classification or lifecycle acceptance was invented. The recovery procedure is tailored to this exact mistaken bootstrap collision; not a generalized upstream feature.
