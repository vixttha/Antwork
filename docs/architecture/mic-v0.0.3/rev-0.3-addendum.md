# AM-MIC-001 Revision 0.3 — reconciled planning addendum
This addendum extends the original issue body (Rev 0.2) without deleting any original requirement. Where inconsistent, the precise rules below supersede only the indicated fixture choices. LAW-001, RB-001, prior 82 catalog rows and all 590 open legacy obligations remain unchanged. Planning only; no implementation, no test execution, no scientific calibration. Numerical defaults are engineering fixtures.

## G-01: 12 integrated topics
| Topic | Existing contract | Reconciled design |
|---|---|---|
| P-17 | P-01/04/05/13 | Single existing selector at 20-tick reconsideration; incumbent remains if eligible unless challenger exceeds incumbent by at least 500 bp. Ordinary commitment minimum 20 ticks from acceptance; switched-away goal cooldown 20 ticks; invalidation, emergency and terminal bypass commitment/cooldown. Recompute live incumbent score; completed goal no longer incumbent. Cancel/release matching claim once on switch, no second arbiter. |
| P-18 | P-04/07/09 | Use existing exploration affinity, recruitment threshold and risk tolerance only, fixture seeded initialization outside brain; no persistence/activity/new personality attributes. Existing M confidence supplies familiarity, no arbitrary personality layer. |
| P-19 | P-08/10/15 | Emergence through local valid observation/report, same-scope trail, reinforcement, decay, crowd suppression and advisory demand. Distinct verified successful report adds signal once; cancelled/stale/failed reports do not. Fixture depletion invalidates resource and demand when observed; trail decays, no magical global knowledge or actual inventory effects. |
| P-20 | P-01/03 | Fixture adapter publishes at most 16 observed targets, local Manhattan radius 4 inclusive (not species data); valid scoped report may include remote target, labeled provenance. Age/revision/source and scope checked; stale/future/unloaded/foreign invalid. No unbounded world read. |
| P-21 | P-07/08/11 | Existing 16 discovery + 8 outcome entries only; routes scoped, expired at existing TTLs, relevant edge invalidation not whole-map knowledge. No added map storage or movement implementation. |
| P-22 | P-07/09 | External biology owns stage; immutable trait snapshots and existing confidence +500/-1000, 0..10000, outcome TTL apply. No new developmental transition, learned weights, inheritance generation or gene writes. |
| P-23 | P-10/13 | Single physical target across colonies, matching generation, lease 40 ticks. On worker unavailable release matching claim exactly once; valid demand may remain, another eligible worker competes at permitted epoch; no new worker created. No multiple simultaneously held target claims per individual in this fixture, preventing circular wait. |
| P-24 | P-06/10/11 | Reuse bounded planner and existing movement fixture. Invalid routes removed; alternatives only among observed eligible targets; shortages remain unresolved if impossible; no resource production or omniscient search. |
| P-25 | P-02/06/12/13 | Existing outcome slots store per-key retry counters (no extra memory), key ant/goal/target/relevant revision. Three verified failures max per 80-tick failure window after third, backoff 20 then 40 ticks; third failure blocks 80 ticks; expiry/new relevant revision permits fresh attempt. No feedback for stale/cancelled. Progress timestamp changes only on valid accepted advance; 40 ticks no progress triggers cleanup, earlier existing deadlines dominate. Repeated failure count saturated; no same-tick retry. Fairness test scoped to ready controlled workload, not perpetual critical overload. |
| P-26 | P-12/15 | Five logical-duration fixture tests (1200/12000/72000/576000/1728000 ticks) with 16 ants, 1 scope, fixed seed and bounded workload; existing 10k stress at 256 retained. Long replay 72000 ticks, checkpoint every 1200; timeout/failure blocks, no claim of elapsed real game time. No budget or storage cap relaxed. |
| P-27 | P-03/09/14 | Same shared engine; synthetic profile variations only, validated existing behavior tokens, revision and trait range. No arbitrary executable callbacks, dynamic new species or profile-owned decision engine. |
| P-28 | P-14/16 | Report completion count/feasible offered tasks, switches/decision epochs, denied or duplicate commits, recovery ticks, distinct achieved goals/eligible goals, repeated failed attempts and high-water counts. Controlled fixtures only; blocked tasks explicit and zero safety violations. No gameplay quality/calibration claim. Existing audit/regression required. |

## G-02: stable ID reconciliation
64 original independent criteria retained, 56 candidates individually reviewed: 26 independent additions, 12 additional assertions in existing cases, 18 alias-only proposals. **90 independent acceptance gates**, 12 extensions mandatory in corresponding gates, 18 aliases remain traceable. The former 120 is a proposal ID count, not an independent test count. All execution statuses NOT RUN. IDs are stable; do not renumber or delete prior 82 catalog criteria.

| Proposed ID | P | Disposition | Setup | Expected |
|---|---|---|---|---|
| MIC-AC-65 | P-19 | Extend MIC-AC-33 | Two eligible workers sample the same scoped trail at threshold 3000; one below threshold. | Only eligible above-threshold worker is recruited; no global assignment. |
| MIC-AC-66 | P-19 | New independent | Successful report by worker with base 1000; repeat distinct verified report; compare failed/cancelled one. | Only successful distinct report deposits; saturation/headroom rules apply, duplicate report no effect. |
| MIC-AC-67 | P-19 | Alias MIC-AC-34 | Existing decay/diffusion oracle. | Same as 34; no separate criterion. |
| MIC-AC-68 | P-19 | New independent | Authoritative observed resource becomes depleted; old trail and demand still present. | Resource goal invalid immediately on relevant snapshot; no new successful deposit; old trail decays normally. |
| MIC-AC-69 | P-19 | New independent | Two workers have disjoint local targets, same fixture scope; replay. | Each may choose only own visible/valid communicated targets; independent exploration streams reproducible. |
| MIC-AC-70 | P-20 | New independent | Adapter fixture observation radius 4 Manhattan cells; targets at 4 and 5, unobserved query attempted. | Only radius≤4 local targets or valid scoped reports permitted; no omniscient query. |
| MIC-AC-71 | P-20 | Extend MIC-AC-38 | Supply expired observation, future tick and revision mismatch. | Expired/future/stale excluded; never creates eligible target. |
| MIC-AC-72 | P-21 | Extend MIC-AC-38 | Cached route shares a changed edge; independent route unchanged. | Only matching route invalid; no movement committed from invalid memory. |
| MIC-AC-73 | P-23 | Alias MIC-AC-22 | Demand changes utility without overriding gate. | Same as 22. |
| MIC-AC-74 | P-23 | New independent | Holder dies; second eligible worker has valid demand and can schedule. | Matching lease released/expired before second claims; no duplicate custody; demand persists if still valid. |
| MIC-AC-75 | P-23 | Alias MIC-AC-44 | Reacquire after stale cancellation. | Same as 44. |
| MIC-AC-76 | P-24 | Extend MIC-AC-41 | No resource target in bounded view, demand remains. | No invented resource; WAIT_SAFE only if eligible; demand expires normally. |
| MIC-AC-77 | P-24 | New independent | Known route blocked; fixture contains a second observed reachable target. | Invalidate first and try alternative only at next permitted epoch; no teleport, no global map. |
| MIC-AC-78 | P-24 | Alias MIC-AC-19 | Equal score conflict with multiple ranked signals. | Same deterministic ties; 22 covers emergency. |
| MIC-AC-79 | P-19 | Alias MIC-AC-35 | Foreign colony/dimension signal. | Same as 35 and 40. |
| MIC-AC-80 | P-19 | Extend MIC-AC-60 | Trace integrated sequence. | Every collective effect traceable to individual accepted intent or authoritative demand, no centralized goal assignment. |
| MIC-AC-81 | P-17 | Alias MIC-AC-60 | One active goal and commit. | Same as 60; 04 covers invalidation. |
| MIC-AC-82 | P-17 | Alias MIC-AC-22 | Emergency invalidates ordinary work. | Same as 22 with 04 cleanup. |
| MIC-AC-83 | P-17 | New independent | Commit at tick 100; challenger valid with high score at tick 119 and 120. | No ordinary switch before 120; at 120 evaluate using hysteresis; invalidation/terminal exempt. |
| MIC-AC-84 | P-17 | New independent | Eligible incumbent score 5000; challengers 5499 and 5500 at permitted epoch. | Retain for 5499; switch for 5500; hard gate always superior. |
| MIC-AC-85 | P-17 | New independent | Switch away from eligible goal at tick 120; challenger becomes old goal at 139 and 140. | Ordinary return blocked before 140; allowed at 140 if score passes; emergency exempt. |
| MIC-AC-86 | P-25 | New independent | Same ant/goal/target/relevant revision fails three times. | Three attempts max for same failure key until new relevant observation/revision or fresh expiry; fallback. |
| MIC-AC-87 | P-25 | New independent | Attempts fail at 100,120,160 (no invalidation). | Retry delays at least 20 then 40 ticks; after third block for 80 ticks then fresh eligibility only. |
| MIC-AC-88 | P-25 | New independent | Same goal/target+plan step+relevant revision+outcome repeated 3 verified failures. | Counter saturates at 3; recovery once; no extra same-tick selector. |
| MIC-AC-89 | P-25 | Extend MIC-AC-55 | Mutual claim contention with feasible alternative and critical backlog drained. | No circular waiting for multiple claims; bounded backoff/release, feasible alternative can progress. |
| MIC-AC-90 | P-25 | New independent | Running plan makes no verified progress for 40 ticks; fresh progress before threshold in control. | Cancel at 40; control resets progress timestamp only on verified progress; deadlines still apply. |
| MIC-AC-91 | P-25 | Alias MIC-AC-43 | Lease expires exactly at deadline. | Same as 43. |
| MIC-AC-92 | P-25 | Alias MIC-AC-13 | Double cancellation. | Same as 13/44. |
| MIC-AC-93 | P-25 | Alias MIC-AC-31 | Impossible objective fallback. | Same as 31. |
| MIC-AC-94 | P-25 | Alias MIC-AC-03 | Terminal irreversible. | Same as 03. |
| MIC-AC-95 | P-25 | New independent | 256 eligible ants, no permanent critical saturation; rotate active ready cursors. | Every continuously ready ant served within 256 eligible scheduler ticks under controlled workload; report any starvation. |
| MIC-AC-96 | P-25 | Alias MIC-AC-55 | Critical overload and quiescence. | Same as 55. |
| MIC-AC-97 | P-18 | New independent | Fixture assigns expressed traits from explicit independent seeded setup stream, same and changed seed. | Identical seeded setup reproducible; different seeds may differ; no inheritance generation or runtime mutation. |
| MIC-AC-98 | P-18 | Extend MIC-AC-23 | Trait 0,10000 and out-of-range; missing optional. | Valid bounds accepted, invalid rejected, neutral fixture value only if absent. |
| MIC-AC-99 | P-18 | Alias MIC-AC-46 | Unsupported behavior cannot be enabled by traits. | Same as 46. |
| MIC-AC-100 | P-22 | Extend MIC-AC-17 | Authority transitions fixture snapshot from nonadult to adult and back incompatible revision. | Brain gates reflect only current authority; no brain-authored developmental change. |
| MIC-AC-101 | P-22 | Extend MIC-AC-39 | Verified task successes/failures update existing M confidence. | Bounded +500/-1000, scoped valid outcome; no new trait dimension. |
| MIC-AC-102 | P-22 | Alias MIC-AC-38 | Experience expires; saturation tested by 39. | Existing 38/39. |
| MIC-AC-103 | P-22 | Alias MIC-AC-45 | Immutable inherited inputs. | Same as 45. |
| MIC-AC-104 | P-18 | New independent | Two eligible workers with different valid expressed exploration affinities and same candidate context. | Expected utility variation exactly P-04; deterministic, no caste change. |
| MIC-AC-105 | P-26 | New independent | Run 1200 logical ticks seeded fixture. | All per-tick caps, conservation and no duplicate commits hold; report hash. |
| MIC-AC-106 | P-26 | New independent | Run 12000 logical ticks seeded fixture. | Same invariants through longer sequence; no permanent saturation assumed. |
| MIC-AC-107 | P-26 | New independent | Run 72000 logical ticks with periodic route and demand changes. | Same invariants; bounded recovery and counters; report digest. |
| MIC-AC-108 | P-26 | New independent | Run 576000 logical ticks, fixed fixture seed and workload; free runner timeout bounded. | Same invariants and cap checks; timeout is blocked not pass. |
| MIC-AC-109 | P-26 | New independent | Run 1728000 logical ticks, fixed fixture 16 ants, 1 scope, bounded workload, free standard runner. | Same invariants; report timing and high-water marks, no real 24h run required. |
| MIC-AC-110 | P-26 | Extend MIC-AC-49 | Record high-water memory/field/claim counts during endurance; expire entries. | All P-07/P-08/P-10/P-12 caps hold, no monotonically leaked live objects after quiescence. |
| MIC-AC-111 | P-26 | Extend MIC-AC-54 | At every endurance checkpoint compare protected population/custody/nutrition digests. | No unexplained mutation; per-fixture conservation. |
| MIC-AC-112 | P-26 | New independent | Repeat identical 72000-tick fixture seed/event order. | Canonical final and periodic checkpoint hashes equal; traces/timing excluded. |
| MIC-AC-113 | P-27 | Extend MIC-AC-46 | Profile with unknown/duplicate capability or bad trait range/version. | Reject before execution, no dynamic callbacks. |
| MIC-AC-114 | P-27 | New independent | Two synthetic profiles with different allowed behavior tokens use same engine and test adapter. | Same selector/FSM/planner instance type/contract; differing eligible sets only. |
| MIC-AC-115 | P-27 | Alias MIC-AC-46 | Unsupported capability rejected. | Same as 46. |
| MIC-AC-116 | P-27 | New independent | Profile A accepts behavior; B denies; swap profile revision and replay stale A intent. | B never inherits A cache/lease/eligibility; stale intent rejected. |
| MIC-AC-117 | P-28 | New independent | Feasible fixture with 4 nonexclusive discovery objectives and 4 workers, 1200 ticks; one blocked control. | Report completion, switches, duplicates, retries, recovery latency with denominators; all feasible work completes in controlled case; blocked reported, zero violations. |
| MIC-AC-118 | P-28 | Alias MIC-AC-24 | Trace reconstructs selector score. | Same as 24; 57 covers replay. |
| MIC-AC-119 | P-28 | New independent | Compare two fixed engineering fixture configurations using identical seeds and inputs. | Record metrics/parameters and reproducibility; no biological calibration or automatic tuning claimed. |
| MIC-AC-120 | P-28 | Alias MIC-AC-58 | Baseline regression unchanged. | Same as 58 and 59. |

## Native planning records
- [Provenistem reconciliation](https://github.com/vixttha/Antwork/blob/c0618111fc0e05fa261a0309b76c55953baca278/antwork-reconciliation/MIC-planning-matrix.json): original 82 native criteria retained, candidate mapping prepared, [native run passed](https://github.com/vixttha/Antwork/actions/runs/51833269754).
- [Lydite planning catalog](https://github.com/vixttha/Antwork/blob/b5c2c13deea458c2dd2d830433bffa1ed40800e0/adopter/antwork-v003-cases.md): all 90 independent gates plus 30 traceable extension/alias references; [native validator passed](https://github.com/vixttha/Antwork/actions/runs/51833300046).
- [Veraphify evidence plan](https://github.com/vixttha/Antwork/blob/9a70fd2191e445faa5181dc4ef4b0c09870d3f8a/adopter/antwork-v003-evidence-plan.json): prepared exact case requirements, no execution evidence or new archive asserted.
- Code Stack [native baseline review passed](https://github.com/vixttha/Antwork/actions/runs/51833216247) at 141863fca1c141e8cedfb12dec6364411b623b7e; no dependency changes approved.
- A.R.C.H. first postmerge native observation passed but publication halted on concurrent readme-hq movement; refresh after tool ref changes required.

No freeze/implementation until required receipts and owner authorization. This comment is a candidate addendum, not a cryptographic approval or release clearance.