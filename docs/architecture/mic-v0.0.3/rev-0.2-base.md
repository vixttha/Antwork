# AM-MIC-001 — Mechanical Intelligence Core, v0.0.3 planning specification (Rev 0.2 candidate)

**Status: P-01–P-16 design complete as a proposed engineering baseline; triple-checked planning; pending owner acceptance and operational readiness. No gameplay implementation authorized, no MIC tests run.** 2026-12-25.

## Authority and evidence pins
- LAW-001: everything mechanical; no runtime AI/LLM/ML/neural/generative models or external AI services. Conventional handwritten deterministic algorithms only. Single-agent workflow: Head → Worker → Validate → Internal Auditor → Head. Free public GitHub-hosted runners only.
- Integrated v0.0.2 baseline: [0185b0a](https://github.com/vixttha/Antwork/commit/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d), [PR #1](https://github.com/vixttha/Antwork/pull/1), [exact-commit CI 51830640480](https://github.com/vixttha/Antwork/actions/runs/51830640480) (completed/success, verified live). Historical baseline 185 unit scenarios, 3 GameTests; must rerun when implemented.
- [RB-001 normative text](https://github.com/vixttha/Antwork/blob/368ff09911877f20f7fac0251dee584b007299e4/docs/architecture/RB-001-replacement-baseline-candidate.md), blob 2ef497fe196547d2ef0d980da7e18a61cfc48a5c; [ratification](https://github.com/vixttha/Antwork/blob/phase-0-closure/docs/architecture/RB-001-ratification.md). Replaces unavailable historical prose; no equivalence to original FS/BS/TS clauses is asserted.
- [Legacy obligation register](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/evidence/obligation-index.csv), blob 690f2235c063e5f0c3b8a33c4dcda25fcedaa260; 590 unique IDs, all open. [Provenistem 82-row matrix](https://github.com/vixttha/Antwork/blob/a601151d2e93c7303e79ddb1ce68bbe233f0c1d8/antwork-reconciliation/MR-003-acceptance-matrix.json), unchanged (3 scope-pass, 50 partial, 29 not implemented).
- main initially observed at 0a92c26b647db83bc7d9739eca50c62f67354451. A.R.C.H. canonical observation at d5c9f739789c9f1107a9018e3ae6a947017a5eae has not been natively refreshed after merger; no classification/membership authority inferred. Issue #2 is separate.
- Scope: headless reusable brain and fixture adapters, not Minecraft entity AI integration, full biological simulation, genetics, combat, companions, construction, player UI, world persistence, new species, release or tag. Species 001 Lasius niger remains provisional, no soldier caste. Numerical weights/caps/TTLs are proposed engineering fixture defaults, not species facts. No changes to source branches for this planning record.

## Design contracts
### P-01 — Mechanical execution cycle
**Trace:** RB-M01 RB-M04 RB-M11 RB-M13. **Boundary:** Existing DecisionCandidate/MechanicalDecisionEngine, TickBudgetScheduler, IdempotentLedger and AntworkServerRuntime; extend via adapters, no second engine.

Read immutable server snapshot (tick, world/dimension, AntId, ColonyId, profile version, lifecycle, revision, bounded perceptions and demand); reject mismatched identity or stale revision. Process terminal/invalidation events and lease expiry, then update due signal/memory maintenance, evaluate eligible goals through the existing MechanicalDecisionEngine exactly once per decision epoch, plan if needed, tick the active tree and FSM, validate the single intent against revision/lease/current eligibility, commit once, then record feedback and read-only trace. No parallel arbiter. Continuations do not invoke selector every tick: reconsider every 20 ticks or on invalidation; safety events cancel immediately, never override biological death. Only scheduler/server thread mutates authoritative state. At most one accepted action per ant per tick; zero is legal.

Snapshot contract: max 16 distinct observed targets/ant, max 16 total candidates/epoch (one per goal/target pair), IDs canonical and bounded 128 UTF-8 bytes, monotonically nonnegative tick/revision with checked expiry arithmetic; oversize/duplicate keys reject rather than truncate required state. Adapter chooses bounded published snapshot only; no unbounded world query. Canonical ant ordering uses full identity (not hash iteration); canonical digest includes normalized identity, state, intent outcome and revision, excludes optional trace/timing.

### P-02 — Individual behavioral state machine
**Trace:** RB-M02 RB-B01 RB-B10 RB-B15. **Boundary:** Separate behavioral state from biological lifecycle; AntBiologicalState/LifecycleRules own age, injury, death.

States IDLE, SENSING, PLANNING, EXECUTING, WAITING, RECOVERING, TERMINAL. IDLE→SENSING→PLANNING or EXECUTING (valid cached plan); PLANNING→EXECUTING or RECOVERING; EXECUTING→WAITING (bounded pending result), IDLE (complete), or RECOVERING (failure); WAITING→EXECUTING or RECOVERING; RECOVERING→IDLE after cleanup. Any nonterminal state→TERMINAL only on authoritative death; terminal absorbs all future inputs. One transition per decision microstep; at most four per agent tick, retain continuation if exhausted. Rejected transitions leave state unchanged. Missing perception or eligibility causes recovery/idle, not death. No new life-stage transitions in brain.

### P-03 — Goals and primitive actions
**Trace:** RB-M04 RB-M05 RB-M12 RB-T08. **Boundary:** SpeciesProfile.supportedBehaviors existing tokens; explicit ability map for minimal fixture primitives; no unsupported species claim.

Six families with fixed stable IDs: SURVIVE (RETREAT_TO_SAFE, WAIT_SAFE); EXPLORE (SCAN_LOCAL, MOVE_TO_KNOWN); FORAGE (LOCATE_FOOD, MOVE_TO_FOOD, OBSERVE_RESOURCE, REPORT_DISCOVERY, RETURN_HOME); SOCIAL (SAMPLE_SIGNAL, REPORT_DISCOVERY); COLONY_WORK (CLAIM_TASK, INSPECT_TASK, REPORT_TASK, RELEASE_TASK); MAINTAIN (WAIT_SAFE, RETURN_HOME). Headless fixture only: inspect/report/move intent does not alter Minecraft blocks, actual inventory, nutrition, population or ownership. Hard gates require alive adult, valid identity/profile, active individual fidelity, supported behavior token, valid target and applicable authority. Worker-only for forage/task/trail; queen and male only safe idle/observation where supported, no soldier; no attack, egg laying, excavation, brood transfer or player orders. Terminal emits no intent; WAIT_SAFE needs no task/movement.

Capability mapping and intent oracle: SURVIVE/MAINTAIN require generic alive adult individual plus read-only safe target (or no target for WAIT_SAFE); not a new profile capability. EXPLORE, FORAGE and SOCIAL trail sampling/reporting require worker plus existing `foraging` (trail sampling additionally `trail_recruitment`). COLONY_WORK requires worker plus existing `foraging` and explicitly typed fixture task `RESOURCE_OBSERVATION` (no arbitrary task); no real nest labor. SCAN_LOCAL/LOCATE_FOOD/OBSERVE_RESOURCE/SAMPLE_SIGNAL/INSPECT_TASK read a fixture observation; MOVE_* and RETURN_HOME request fixture navigation; REPORT_* emits deduplicated observation/task outcome, with trail deposit a bounded report-side staged effect when eligible; CLAIM/RELEASE are ledger-only; WAIT_SAFE yields no-effect receipt. Missing target means ineligible except safe no-target WAIT. Queen/male can WAIT_SAFE; RETREAT only when generic valid safe target, no worker duties. Six families are planning categories, not six new production game features.

### P-04 — Utility, gates and selection
**Trace:** RB-M04 RB-M05 RB-M09 RB-M11. **Boundary:** 45/25/15/10/5 proposed engineering fixtures, not biological calibration; exact examples: all max=10000, all zero=0, N=10000 only=4500.

Use integer basis points [0,10000]. Eligible candidates only: U=floor((45N+25D+15S+10M+5T)/100), N need/urgency, D authoritative demand, S local signal, M valid memory confidence, T expressed trait modifier normalized, neutral absent terms=0 except neutral T=5000. Use long intermediate, strict input range, no hidden defaults for missing required data. Safety veto makes non-survival ineligible under authoritative emergency. Stable canonical candidate order (goal ID, target ID), priority ranks SURVIVE=0, MAINTAIN=1, FORAGE=2, COLONY_WORK=3, SOCIAL=4, EXPLORE=5; existing engine highest score then lower rank then canonical first. v003 integrated profile sets existing jitter=0 (existing public API behavior unchanged; baseline jitter may reach 11000), seeded exploration uses independent stream only to choose among equal-cost candidate targets before sorting. No negative scores, no learned weights. Existing goal retained until next reconsideration unless invalidation. If no eligible goal return no intent; WAIT_SAFE only if eligible.

Factor contract: N is a typed goal urgency input from authoritative biological/environment snapshot (survive emergency/hazard, maintain rest/home, forage resource need, explore discovery opportunity, social signal opportunity, colony work task urgency). Fixture supplies integer values directly; no guessed real hunger thresholds. D only for matching valid task, S only for matching scoped sampled signal (otherwise zero), M matching nonexpired verified observation, T expressed exploration affinity for explore, risk tolerance for survival (higher risk tolerance maps to lower preference: 10000−trait), recruitment affinity represented as 10000−threshold for social/forage, neutral 5000 for maintenance/work. Missing optional factors 0, neutral T as described; explicitly supplied T=0 remains valid. At most one candidate per goal/target, deterministic rejection of duplicate keys; no hidden early return based on unordered map.

### P-05 — Behavior trees and leaf execution
**Trace:** RB-M02 RB-M03 RB-M04. **Boundary:** Fixture trees: forage sequence observe→move→report→return; task sequence claim→inspect→report→release. Leaf registry fixed, no arbitrary executable configuration.

One tree for chosen goal, not a goal selector. Immutable typed nodes SEQUENCE, SELECTOR (fallback among alternatives inside same goal only), CONDITION, ACTION; outcomes SUCCESS/FAILURE/RUNNING. Sequence left-to-right, selector first success/running, condition read-only. Running cursor resumes next scheduled tick; already successful children not replayed; any new goal or invalidation cancels active leaf once and releases claims. Iterative traversal, reject cycles, shared mutable node instances, invalid child count, depth>8, nodes>64, budget>32 node visits per ant tick; exhaustion yields continuation, not success. Action leaf stages intent only; only central commit applies effect. Cancellation is idempotent.

Tree templates: survive selector [sequence safe-target condition→RETREAT_TO_SAFE, WAIT_SAFE]; explore sequence SCAN_LOCAL→MOVE_TO_KNOWN; forage sequence LOCATE_FOOD→MOVE_TO_FOOD→OBSERVE_RESOURCE→REPORT_DISCOVERY→RETURN_HOME; social sequence SAMPLE_SIGNAL→REPORT_DISCOVERY; colony work sequence CLAIM_TASK→INSPECT_TASK→REPORT_TASK→RELEASE_TASK; maintain selector [sequence home-target condition→RETURN_HOME, WAIT_SAFE]. Planner may supply a legal subset/alternative only from chosen template's typed catalog and must meet that goal's declared terminal predicate; planner never creates a second top-level choice. Leaves consume at most one accepted intent per tick; additional leaves resume later. Failed claim skips inspection/reporting and recovers.

### P-06 — Mechanical goal planning
**Trace:** RB-M06 RB-M11 RB-M12. **Boundary:** Planner returns immutable sequence with revision/preconditions; not Minecraft pathfinding; no global optimum claim beyond bounded fixture.

Bounded on-demand uniform-cost search (Dijkstra, nonnegative integer costs 1–10000) over compact immutable predicate/action states from P-03. Stable tie by cost, depth, action ID and canonical state key; best-cost dedup; cap 128 expanded states, frontier 256, max plan length 8, action definitions 32; each expansion charged to global meter. Yield/resume at per-tick slice 16 expansions; planning deadline 20 ticks from request, then deterministic failure. No plan if prerequisites impossible; no unbounded recursion or callback; invalidation drops plan on relevant perception, revision or lease change. Fallback WAIT_SAFE if eligible or no intent; replan at next decision epoch, never spin.

Goal predicates: safe receipt or verified safe location; exploration observation+visited target; forage observation+report+return; social valid sample+report; colony valid claim+inspection+report+release; maintenance returned home or safe wait. Preconditions/effects are abstract planner facts, not actual effects; a leaf validates live preconditions at execution. Canonical state is fixed bitset plus bounded target/task identity; positive costs and deterministic best-cost ordering, no retry on same invalid request.

### P-07 — Memory and mechanical adaptation
**Trace:** RB-M08 RB-M11 RB-B15. **Boundary:** Use tick time and bounded primitive values; no arbitrary serialized runtime objects, no ML.

Individual: 16 discovery/location records + 8 recent outcome records; colony: 128 aggregate observations per colony, global 64 colonies in fixture. Entries store bounded key, observation tick, expiry, confidence bp, source identity and revision; valid until tick<expiry. Fixture TTL 200 ticks for individual discoveries, 80 for outcomes, 400 colony observations. Read does not refresh TTL; only verified new observation may update. Fixed learning rule: verified success +500 confidence, verified failure -1000, clamp 0..10000, no feedback for stale/denied/cancelled intent; no changes to inherited data. Deterministic eviction expired first then oldest observation tick, lower confidence, canonical key. Isolate colony and dimension; unknown input neutral. Versioned deterministic in-memory snapshot round-trip and malformed rejection; actual world save/migration deferred, never claim durable persistence.

### P-08 — Pheromone fields and route network
**Trace:** RB-M05 RB-M07 RB-M13. **Boundary:** No real chemical concentration or world spawn calibration; bounded field work replaces full scan in scheduled hot path while preserving old API tests.

Retain existing FORAGING_TRAIL, HOME_VECTOR, ALARM, CONSTRUCTION_CUE; only trail/home/alarm fixture intents when profile permits; construction stays dormant. Scope sparse field by world/dimension+colony, coordinates canonical including negative/chunk boundaries; maximum 1024 entries per scope, 64 scopes, global 8192 entries and 256 route edges per scope/global 2048 (64 scopes shared with colony cap). Maintain existing recruitment threshold and crowding/headroom suppression; fixture base=1000, threshold=3000, crowd cap=8. Every 20 ticks logical decay 250 bp; diffusion on same epoch: floor(post-decay intensity/16) to each of four horizontal neighbors only from staged snapshot, subtract emitted amounts; reject unloaded/invalid/capacity destination and retain its share at source. Clamp destination overflow; account explicit saturation/eviction loss. Incremental maintenance uses generation snapshot, publish only complete epoch, stage bounded by same caps; if overdue, read expired signal as zero and discard unpublishable epoch, no authority lost. Route edges between observed same-scope cells, expire 200 ticks; invalidate on changed terrain/revision or unloaded endpoint; advisory only. At capacity reject new scope, deterministic existing weakest-entry eviction per original rule, no cross-scope sampling or writes.

Scope cap behavior: if global storage is full, accept only replacement/eviction within the same scope according to its own weakest-entry rule; otherwise reject new insertion, never steal another colony's entries. Process diffusion proposals in canonical source/channel/neighbor order from immutable generation, destination capacity is allocated deterministically, rejected shares stay with source; saturation loss explicitly counted. One published generation plus one staged generation, each individually capped at 8192 entries/2048 edges; total temporary allocation maxima 16384 entries/4096 edges plus bounded metadata. At expiry/deadline signals without current valid generation read as zero; skipped optional maintenance may only remove advisory benefit. No atomic whole-map copy in tick: bounded cursors, pointer publication, charged cleanup.

### P-09 — Inherited influence boundaries
**Trace:** RB-M09 RB-T09 RB-B15 RB-T03. **Boundary:** No changes to genetics owner or progression; full inheritance/expression science stays open.

Read-only separate immutable inherited and expressed trait snapshots, validated against profile and stable lineage/ant/revision. Fixture inputs: exploration affinity, recruitment threshold, risk tolerance, each 0..10000; only expressed value influences T/threshold; absence of optional trait uses labeled fixture neutral 5000 (recruitment threshold fixture 3000). No mutation, inheritance, caste changes, major specialization, or biological adaptation generated by brain. Species capabilities always dominate traits; unknown profile or invalid data fails closed; synthetic second-profile fixture validates shared engine, not new species.

### P-10 — Colony demand and reservations
**Trace:** RB-M05 RB-M12 RB-B15. **Boundary:** Reuse ExclusiveReservationTable semantics with generation and capacity adapter; existing holder check alone is insufficient against stale same-holder reclaims.

Demand record: colony, world/dimension, task ID/type, target, priority bp, revision, expiry. Max 128 active tasks/colony, global 1024, valid only tick<expiry; demand supplies D but never grants eligibility. Exclusive target key includes world/dimension + canonical resource/target identity (not colony when same physical target), holder AntId and lease token/generation; same target cannot be claimed by two ants including cross-colony contention. Acquire only through server commit after gate check, default 40 ticks, renewal only holder+matching generation and valid task, expiration at currentTick>=expiresAt. Cancellation/death/unload/revision mismatch release matching token once; old token cannot release new claim; retry after backpressure without phantom custody. Cap 1024 active claims globally; reject full; no task execution/inventory transfer until authority owner permits. Demand itself is advisory; no second ant brain.

### P-11 — Navigation/movement boundary
**Trace:** RB-M06 RB-M13 RB-M14 RB-T08. **Boundary:** Actual Minecraft path integration, terrain and movement physics later; test mock and headless server adapter only.

Core emits MOVE intent with target coordinate, scope, ant/colony IDs, snapshot revision, plan/action ID and request ID. Fixture navigation adapter answers SUCCESS/UNREACHABLE/PENDING/STALE; no actual entity pathfinding. One outstanding request/ant, global 128, max 32 navigation work units/tick (fixture graph expansions), 40-tick deadline; deterministic order by request tick then stable ID. Crossing unloaded/foreign scope fails closed; late/out-of-order result cannot move state, consume task or mutate resources. No synchronous unbounded vanilla callback in scheduler. Cancel invalidated request; no superpowers/teleport. Read-only observer can inspect outcome.

### P-12 — Performance, budgets and fidelity
**Trace:** RB-M10 RB-M13 RB-M11. **Boundary:** No hard real-time claim from operation counts. Baseline Runnable scheduler may fail-stop; new bounded tasks avoid arbitrary callbacks.

Proposed fixture caps: max 256 active individual brains, 64 colonies/scopes, 64 brain decisions per tick, 4096 core primitive work units/tick (including every nested expansion, tree node, field entry/neighbor or indexed maintenance, memory/queue operation); reserve up to 1024 of these for critical lifecycle/invalidation/claim cleanup, allow critical to consume remaining budget before optional work. Agent slice 128 units/tick inclusive of all subtasks; stagger by stable rotating cursor, oldest due then stable ID for fairness. Existing queues max 4096 each; admission backpressure for critical and bounded drop/defer optional with counters. No arbitrary callbacks in new hot path; bounded loops/indexed operations, charged staging and publication; no whole-map sort/scan charged as 1. Decisions, maintenance and traces degrade by frequency, not biological invariants. On critical saturation reject new optional work and defer with receipt, backlog observable; no guarantee of real-time latency for unbounded input. Only INDIVIDUAL executes intents; cohort/colony/regional representations remain existing accounted foundation, round-trip protected population/identity/custody for supported individual↔cohort only; no new tier conversion authority. Full Level III remains open. Performance test: deterministic 10k ticks at 256 fixture ants plus overload, cap assertions, report p50/p95/p99 and heap on free runner; no unsupported hardware SLA.

Fairness: no promise under permanent critical saturation; once critical backlog falls within reserved capacity, rotate eligible individual cursor and oldest due work to avoid starvation. Critical tasks are accepted only if queued; pending producer-owned retries are not falsely counted completed. Expired leases/observations are invalid at read/commit even if physical purge is deferred. Budget applies to new core hot path: legacy full-map methods only in bounded fixtures or adapted incremental path, not assumed bounded merely by invocation count. Diagnostic scope caps and separate stage caps must be checked on insertion.

### P-13 — Failure recovery and authority
**Trace:** RB-M02 RB-M12 RB-M13 RB-B10 RB-B14. **Boundary:** Preserve IdempotentLedger and AntworkServerRuntime authority; bounded failure records, no external services.

Expected failure (invalid target, no plan, denied claim, expired request) → RECOVERING, cancel leaves and requests, release matching leases, next tick IDLE/WAIT_SAFE; continue only with new valid snapshot. Duplicate intent ID + revision idempotent; stale result ignored with reason; validate all effects before commit, fixture atomic single-thread mutation only. Unexpected exception before commit: no effect; during unknown/partial effect: fail-stop, quarantine scope and retain evidence; never blindly replay or imply rollback. Reentrant/client mutation denied. Retry only known uncommitted operations with same transaction ID. Dead ant never returns to active state. Durable disk recovery/migration not promised; versioned test snapshots are not world saves.

Demotion/unload cancels active plan/leaf/requests and releases matching claim; promotion starts IDLE with immutable biological identity and fresh snapshot; no replay of old pending intent. All fixture effects (including report-triggered signal/memory updates) validate before mutation and use one idempotency key; unknown partial effects fail-stop, not retry. No durability or transaction rollback claim.

### P-14 — Developer inspector
**Trace:** RB-M14 RB-M04 RB-M13. **Boundary:** Reuse DecisionTrace, expose bounded projection; no inspector authority.

Disabled by default; server/debug test access only; max 64 recent decisions globally, max 16 candidate entries per v003 decision (goal catalog six, bounded alternate targets; at most 16 total), max 2048 bytes serialized per decision, deterministic truncate with count, max 8 trace exports/tick charged as optional. Fields tick/ID/profile version/revision/state, eligible/rejection reason, N/D/S/M/T, score/rank/winner, plan status, lease/result code, budget, RNG domain identifier (not raw world seed); immutable view. Drop/overwrite oldest at cap; disabled vs enabled yields identical authoritative digest. No production player UI, raw seed, chat, or remote model.

### P-15 — Integrated scenarios and dependency order
**Trace:** RB-M01 RB-M05 RB-M06 RB-M07 RB-M12 RB-M13 RB-M14. **Boundary:** Use pure Java fixtures and one dedicated Fabric headless integration GameTest later, preserve existing 185 unit and 3 GameTests.

WP-A contracts/schema/identity/gates (P01–04,P09); WP-B FSM/tree/planner (P02,P05,P06); WP-C memory/signals/demand (P07–10); WP-D navigation, scheduler, recovery, trace (P11–14); WP-E integration (P15–16). Dependency A→B and A→C; B+C→D; all→E; execute sequentially single agent. Scenarios: worker finds synthetic food→reports→trail→second eligible worker samples; contention same target→one claim→expiry/cancel→next claims; emergency invalidates active forage→cleanup→safe intent; terminal death→no decisions; stale nav after revision→no effect; overload optional shed→critical conserved→quiescent drain; same seed/input/ordering replay→same canonical digest; alternate profile denies forage even with high demand. No visual assets/entities/gameplay implementation in planning.

### P-16 — Acceptance, evidence and release gates
**Trace:** RB-M01 RB-M10 RB-M11 RB-M13 RB-M14. **Boundary:** Planning closure is not architecture ratification, implementation/test pass or merge clearance. Free public GitHub-hosted runners only.

64 new acceptance IDs MIC-AC-01..64 below; all NOT RUN (planning only). Each test records fixture seed, setup/input, expected result, actual result, commit SHA, runner/run/job, and artifact digest. Existing 82 Provenistem rows are separate, no change in status until exact evidence; all 590 legacy IDs unchanged and open; no historical equivalence inferred. Complete source/dependency LAW-001 audit, baseline regression, new fixtures, dedicated offline headless server, exact-commit CI and two reproducible JAR hashes later. CodeStack static diff, Provenistem catalog reconciliation, Lydite test catalog and Veraphify evidence native receipts require actual supported runs; A.R.C.H. native lifecycle readback still pending. Single-agent Head→Worker→Validate→Internal Auditor→Head; no merge, tag, release, main change, paid runner or gameplay implementation without explicit authorization.

Acceptance test type tags: 01–56 executable pure-Java/fixture or property/stress tests; 57 replay fixture; 58–59 baseline CI regressions; 60 headless integration; 61 source/dependency review + server witness; 62 build reproduction; 63 native operational evidence; 64 governance/evidence diff. Exact version pins read from integrated baseline; no dependency upgrades implied. Evidence statuses must separate executable PASS from manual/native audit and blocked gates.

## Acceptance matrix (64 NEW criteria; 8 groups of 8)
All rows NOT RUN. Test steps and expected outcomes specify future implementation acceptance, not receipts. MIC-AC numbers are distinct from the existing 82 Provenistem criteria. No legacy obligation is closed.

### State machine
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-01 | P-02; RB-M02 | Start IDLE; supply valid snapshot, plan and accepted leaf across ticks. | Only legal edges in P-02; max four transitions per tick; eventual IDLE after completion. | NOT RUN |
| MIC-AC-02 | P-02; RB-M02 | Force IDLE→EXECUTING without planning/cache and TERMINAL→IDLE. | Both rejected, original state and authoritative digest unchanged. | NOT RUN |
| MIC-AC-03 | P-02 P-13; RB-B10 | Signal authoritative death twice while EXECUTING with claim and request. | TERMINAL once; clean matching claims/requests once; no later intents. | NOT RUN |
| MIC-AC-04 | P-02 P-13; RB-M02 | Invalidate revision while WAITING. | RECOVERING, matching cleanup, then IDLE on next valid tick; stale response ignored. | NOT RUN |
| MIC-AC-05 | P-01 P-02; RB-B15 | Send behavioral transition asking to alter injury, life stage or caste. | Rejected; biological snapshot unchanged. | NOT RUN |
| MIC-AC-06 | P-01 P-02; RB-M11 | Replay same snapshots, seed and event order twice. | Byte-identical canonical state transition sequence. | NOT RUN |
| MIC-AC-07 | P-02 P-12; RB-M13 | Arrange a chain needing five transitions in one tick. | At most four; continuation persists and next tick advances, no duplicate intent. | NOT RUN |
| MIC-AC-08 | P-02 P-14; RB-M14 | Inspect illegal edge and legal edge with inspector enabled. | Both reason codes present; inspector cannot write to FSM; disabled run same state. | NOT RUN |

### Behavior tree
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-09 | P-05; RB-M03 | Sequence children success, failure, success. | Only first two visited; returns FAILURE. | NOT RUN |
| MIC-AC-10 | P-05; RB-M03 | Selector inside one goal: failure, success, unvisited leaf. | Second succeeds; third not visited; goal unchanged. | NOT RUN |
| MIC-AC-11 | P-05; RB-M03 | False read-only condition before ACTION. | Action not called; no intent or state mutation. | NOT RUN |
| MIC-AC-12 | P-05; RB-M03 | Action returns RUNNING then SUCCESS on next tick. | Cursor resumes leaf; prior successful child not repeated; one intent committed. | NOT RUN |
| MIC-AC-13 | P-05 P-13; RB-M12 | Cancel running leaf twice after lease invalidation. | Exactly one cancellation and matching release; no stale later commit. | NOT RUN |
| MIC-AC-14 | P-05; RB-M03 | Compile depth 8 and depth 9 trees plus cyclic node graph. | Depth 8 accepted; depth 9 and cyclic graph rejected before runtime. | NOT RUN |
| MIC-AC-15 | P-05 P-12; RB-M13 | Compile 64 and 65 nodes; execute valid tree needing >32 visits. | 64 accepted, 65 rejected; at most 32 visits/tick, continuation retained. | NOT RUN |
| MIC-AC-16 | P-05; RB-M11 | Run same tree with varied insertion order of registry entries. | Same canonical traversal, leaf results, intent sequence. | NOT RUN |

### Utility selection
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-17 | P-03 P-04; RB-M04 RB-T08 | Dead/nonadult/unsupported caste or high-demand ineligible forage candidate vs eligible safe candidate. | Ineligible never wins; terminal no intent; biological eligibility wins over score. | NOT RUN |
| MIC-AC-18 | P-04; RB-M04 | Evaluate all terms 10000, all 0, N-only 10000, and boundary terms. | Scores 10000,0,4500 respectively in fixture; integrated range 0..10000; legacy API behavior preserved. | NOT RUN |
| MIC-AC-19 | P-04; RB-M11 | Equal score: different ranks; then equal rank reversed input order. | Lower rank wins; exact tie canonical first in both orders. | NOT RUN |
| MIC-AC-20 | P-03 P-04; RB-M04 | No candidates or all fail gates. | Empty selection; WAIT_SAFE only if independently eligible, no implicit action. | NOT RUN |
| MIC-AC-21 | P-04 P-09; RB-M09 | Vary expressed T from 0 to 10000 with fixed others; forbidden capability high T. | Delta 500 bp; no mutation of inherited traits; forbidden remains ineligible. | NOT RUN |
| MIC-AC-22 | P-04 P-10; RB-M05 | Set D from 0 to 10000; set emergency veto with competing trail. | Delta 2500 bp when eligible; emergency makes non-survival ineligible. | NOT RUN |
| MIC-AC-23 | P-01 P-04; RB-M04 | Supply negative, >10000, null required field, duplicate candidate key. | Reject invalid snapshot/candidate before selector; no commit; typed diagnostic. | NOT RUN |
| MIC-AC-24 | P-04 P-14; RB-M14 | Compare selected action against emitted score factors, priority and rejection list. | Trace reproduces selection exactly; 16 entry cap; no gameplay mutation. | NOT RUN |

### Planner
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-25 | P-06; RB-M06 | Fixture goal requires observe→claim→inspect; costs 1,2,3 vs alternate cost 9. | Returns legal cost-6 plan when within bounds; no effects during planning. | NOT RUN |
| MIC-AC-26 | P-06; RB-M06 | Remove prerequisite or give invalid/negative cost. | No illegal plan; invalid definition rejected; state unchanged. | NOT RUN |
| MIC-AC-27 | P-06; RB-M06 | Fixture requiring 8 then 9 actions. | 8 allowed; 9 cannot be returned; explicit bounded failure. | NOT RUN |
| MIC-AC-28 | P-06 P-12; RB-M13 | Graph of >128 expanded states and >256 frontier entries; slice >16. | Expansion/frontier/slice caps respected; failure or bounded continuation; no false SUCCESS. | NOT RUN |
| MIC-AC-29 | P-06; RB-M06 | Unreachable goal and deadline 20 ticks. | Typed no-plan/exhaustion/deadline; no search beyond deadline. | NOT RUN |
| MIC-AC-30 | P-06 P-13; RB-M06 | Invalidate plan prerequisites or lease while cached. | Drop plan before effect; cleanup and replan only after valid snapshot. | NOT RUN |
| MIC-AC-31 | P-06 P-03; RB-M06 | Exhaust planner; safe fallback eligible then ineligible. | WAIT_SAFE intent in first case only; second emits none; no repeated same-tick search. | NOT RUN |
| MIC-AC-32 | P-06 P-04; RB-M11 | Equal-cost alternative actions with randomized input definition order. | Same plan and expansion trace after canonical ordering. | NOT RUN |

### Pheromone and memory
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-33 | P-08; RB-M07 | Deposit base 1000 at empty cell, quality>=3000, crowd=0; repeat below threshold and crowd=8. | First adds 1000, latter zero; prior behavior retained; no negative intensity. | NOT RUN |
| MIC-AC-34 | P-08; RB-M07 | Single 1000 cell decay epoch 250; four loaded empty neighbors. | Post-decay 750; 46 each neighbor, source 566; total 750; blocked neighbor share stays. | NOT RUN |
| MIC-AC-35 | P-08; RB-M07 | Deposit in colony A/dim X at chunk edge and sample A/X adjacent, B/X, A/Y. | Only same-scope valid diffusion visible; foreign scope zero; negative coordinate boundary deterministic. | NOT RUN |
| MIC-AC-36 | P-08 P-12; RB-M07 | Exceed per-scope/global field and route caps; fill scope registry; force saturation. | Counts never exceed caps, deterministic evict/reject; explicit loss; no cross-scope eviction or leak. | NOT RUN |
| MIC-AC-37 | P-07; RB-M08 | Insert 17 discoveries, 9 outcomes, 129 colony entries. | 16/8/128 maxima respected; expired-first eviction then defined tie order. | NOT RUN |
| MIC-AC-38 | P-07 P-08; RB-M08 RB-M07 | Read just before and at TTL; round-trip versioned fixture snapshot; corrupt fixture. | Expires exactly at TTL, read doesn't extend; valid digest preserved, malformed rejected; route invalidation works. | NOT RUN |
| MIC-AC-39 | P-07; RB-M08 | Confidence 9800 success, 300 failure; stale or cancelled response. | 10000, 0 respectively; stale/cancel unchanged; inherited data immutable. | NOT RUN |
| MIC-AC-40 | P-07 P-08; RB-M05 RB-M08 | Observe same resource in two colony/dimension scopes; apply feedback only one. | Other scope unchanged; no feedback from noncommitted intents; demand remains independent. | NOT RUN |

### Colony and traits
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-41 | P-10; RB-M05 | Publish demand priority 10001, expired, wrong colony, then valid. | First three excluded without mutation; valid supplies D only. | NOT RUN |
| MIC-AC-42 | P-10; RB-M12 | Two ants including different colonies claim same physical target simultaneously. | One commit/holder only, loser no custody; stable order. | NOT RUN |
| MIC-AC-43 | P-10; RB-M12 | Claim at tick 100 lease 40; check 139,140; reclaim. | Valid 139, expired 140, new token; stale prior token denied. | NOT RUN |
| MIC-AC-44 | P-10 P-13; RB-M12 | Cancel/death/unload twice; retry stale same-holder release after reacquire. | Matching release once; new token preserved; active claims bounded at 1024. | NOT RUN |
| MIC-AC-45 | P-09; RB-M09 | Attempt to mutate trait snapshot through brain and trace; then compare original. | Immutable; identical inherited/expressed input digest; no inheritance computation. | NOT RUN |
| MIC-AC-46 | P-03 P-09; RB-T08 RB-T09 | Species 001 soldier, queen forage, synthetic profile denies forage, trait=10000. | All forbidden actions ineligible; no unsupported caste or second brain. | NOT RUN |
| MIC-AC-47 | P-01 P-10; RB-B01 RB-M12 | AntId colonyValue disagrees with ColonyId; forged demand targets foreign membership. | Reject before reservation; no ledger/state effects; baseline identity regression retained. | NOT RUN |
| MIC-AC-48 | P-03 P-10; RB-B15 | Run colony-work and forage fixture reporting to completion. | Population, nutrition, inventory and ownership digests unchanged; only fixture report/lease state. | NOT RUN |

### Scheduler, movement and recovery
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-49 | P-12; RB-M13 | Run 10k logical ticks at 256 active ants and 64 scopes with saturated work. | Each tick ≤4096 charged units, per-agent ≤128, ≤64 decisions; output timing/heap distributions, not hardware SLA. | NOT RUN |
| MIC-AC-50 | P-12; RB-M13 | Queue optional first, then accepted critical lifecycle and lease cleanup. | Critical processed before optional, reserved capacity honored, no silent critical drops. | NOT RUN |
| MIC-AC-51 | P-12 P-14; RB-M13 | Flood optional queues/trace requests beyond caps. | Defer/drop with counters, critical digest unaffected; no arbitrary callback in new hot path. | NOT RUN |
| MIC-AC-52 | P-11; RB-M06 RB-M13 | 129 pending nav requests, >32 units per tick, blocked/unloaded target, deadline. | At most128 outstanding and one/ant; ≤32 units, rejection/failure/timeout; no movement mutation. | NOT RUN |
| MIC-AC-53 | P-11 P-13; RB-M12 | Deliver late, duplicate, forged revision and cross-dimension nav result. | Reject all; valid current result at most one commit. | NOT RUN |
| MIC-AC-54 | P-12; RB-M10 | Exercise supported individual↔cohort accounting repeatedly; schedule nonindividual. | Conserve protected identity/custody/population; no individual intent at coarse fidelity. Other transitions explicitly deferred. | NOT RUN |
| MIC-AC-55 | P-12 P-13; RB-M13 | Saturate critical queue then quiesce; inject precommit failure and unknown-effect exception. | Producer backpressure; accepted work drains once after saturation; precommit leaves unchanged; unknown-effect fail-stop retains evidence, no blind replay. | NOT RUN |
| MIC-AC-56 | P-01 P-13; RB-M01 RB-B15 | Client or reentrant callback attempts mutation; duplicate transaction ID and stale revision. | Denied; current server commit at most once; no client authority. | NOT RUN |

### Integration and governance
| ID | Planning / RB | Setup / operation | Expected | Status |
|---|---|---|---|---|
| MIC-AC-57 | P-01 P-15; RB-M11 | Run P-15 scenario replay twice, same fixture inputs/seed/scheduler; add unrelated RNG domain. | Canonical digests equal; unrelated RNG stream doesn't affect decisions. | NOT RUN |
| MIC-AC-58 | P-16; RB-M01 | Run exact baseline 185 unit scenarios plus new MIC tests at candidate commit. | All baseline 185 pass (no deletion/weakening) and all applicable new executable tests pass; report exact counts. | NOT RUN |
| MIC-AC-59 | P-16; RB-M01 | Run baseline three Fabric GameTests at candidate commit. | All three pass unchanged; no skipped assertions; record run and logs. | NOT RUN |
| MIC-AC-60 | P-15; RB-M05 RB-M12 RB-M13 | Headless integration: observation→trail→demand→contention→emergency→terminal/stale result. | Single selector and one intent/ant/tick, no duplicate custody, terminal no action, exact event trace. | NOT RUN |
| MIC-AC-61 | P-16; RB-M01 | Review runtime source/dependency graph and start dedicated offline headless server (after dependencies available). | No prohibited model/inference hooks or external AI services in gameplay, server ready, no paid runner. | NOT RUN |
| MIC-AC-62 | P-16; RB-M11 | Build twice from same commit/pinned inputs in isolated clean workdirs. | Identical SHA-256 JARs; exact runner/toolchain recorded; no version bump outside authorized branch. | NOT RUN |
| MIC-AC-63 | P-16; RB-M14 | Run supported native CodeStack/Provenistem/Lydite/Veraphify procedures and A.R.C.H. refresh; read back records. | Exact commit, actual validation receipts; no fabricated authority; any unsupported/missing evidence blocks clearance. | NOT RUN |
| MIC-AC-64 | P-16; RB-M01 | Compare canonical obligation CSV and existing 82 acceptance IDs with verified baseline; inspect git diff/history. | 590 unique unchanged legacy open, 82 separate historical rows retained, 64 distinct new tests; main/history untouched; no implied obligation closure. | NOT RUN |

## Existing catalog reconciliation (all 82 rows)
Numbers below refer to MIC-AC-xx proposed test IDs, not evidence or completed coverage. A related witness is a partial/scope-bound relationship only. Deferred rows remain tracked and open; no native catalog write or status change authorized by this plan. The prior catalog has 82 criteria, not the previously reported 64. The new 64 cannot replace or be added as authoritative criteria without native reconciliation.

| Prior acceptance ID | Prior status (unchanged) | Planned witness or defer reason |
|---|---|---|
| FEAT-000001/AC-01 | PARTIAL | 57,61 |
| FEAT-000001/AC-02 | PARTIAL | 03,09,17,19,25,31,48 |
| FEAT-000001/AC-03 | PARTIAL | 57,58,59,60,61,64 |
| FEAT-000001/AC-04 | NOT-IMPLEMENTED | 01,02,04,08 |
| FEAT-000001/AC-05 | NOT-IMPLEMENTED | 09,10,11,12,14,15,16 |
| FEAT-000001/AC-06 | SCOPE-PASS | 17,18,19,20,24 |
| FEAT-000001/AC-07 | NOT-IMPLEMENTED | 25,26,27,28,29,30,31,32 |
| FEAT-000001/AC-08 | NOT-IMPLEMENTED | 37,38,39,40 |
| FEAT-000001/AC-09 | PARTIAL | 06,16,19,32,57,62 |
| FEAT-000001/AC-10 | PARTIAL | 08,24,51,63 (synthetic second-profile fixture: 46) |
| FEAT-000002/AC-01 | SCOPE-PASS | 33,34,36 |
| FEAT-000002/AC-02 | PARTIAL | 22,33,34,35,36,40 |
| FEAT-000002/AC-03 | NOT-IMPLEMENTED | 22,40,41,60 |
| FEAT-000002/AC-04 | PARTIAL | 33,34,35,36,38 |
| FEAT-000003/AC-01 | PARTIAL | 05,55 |
| FEAT-000003/AC-02 | PARTIAL | 03,05,47,48 |
| FEAT-000003/AC-03 | PARTIAL | 47 (identity boundary) |
| FEAT-000003/AC-04 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000003/AC-05 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000003/AC-06 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000003/AC-07 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000003/AC-08 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000003/AC-09 | PARTIAL | 05,48,56 (authority boundary) |
| FEAT-000004/AC-01 | SCOPE-PASS | 21,46 |
| FEAT-000004/AC-02 | PARTIAL | 46 (profile boundary only) |
| FEAT-000004/AC-03 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-04 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-05 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-06 | PARTIAL | 46 (fail-closed profile boundary) |
| FEAT-000004/AC-07 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-08 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-09 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-10 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000004/AC-11 | PARTIAL | 17,46 (behavior boundary only) |
| FEAT-000004/AC-12 | PARTIAL | 46 (synthetic fixture only) |
| FEAT-000005/AC-01 | PARTIAL | 42,43 |
| FEAT-000005/AC-02 | PARTIAL | 42,43,44,55 |
| FEAT-000005/AC-03 | PARTIAL | 13,42,43,44,47,53,60 |
| FEAT-000006/AC-01 | NOT-IMPLEMENTED | 38,54 (fixture snapshot only) |
| FEAT-000006/AC-02 | PARTIAL | 47,54 (no world reload) |
| FEAT-000006/AC-03 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000007/AC-01 | NOT-IMPLEMENTED | defer: inheritance |
| FEAT-000007/AC-02 | NOT-IMPLEMENTED | 21,45 (read-only boundary) |
| FEAT-000007/AC-03 | NOT-IMPLEMENTED | 21,45 (input boundary only) |
| FEAT-000007/AC-04 | NOT-IMPLEMENTED | 45,46 (read-only input boundary) |
| FEAT-000008/AC-01 | NOT-IMPLEMENTED | defer: specialization |
| FEAT-000008/AC-02 | NOT-IMPLEMENTED | 45,46 (no specialization implementation) |
| FEAT-000009/AC-01 | NOT-IMPLEMENTED | defer: habitat |
| FEAT-000009/AC-02 | NOT-IMPLEMENTED | 48 (no world/custody mutation) |
| FEAT-000010/AC-01 | NOT-IMPLEMENTED | defer: survival calibration |
| FEAT-000010/AC-02 | PARTIAL | 17,22,48 (input boundary only) |
| FEAT-000010/AC-03 | NOT-IMPLEMENTED | defer: distinct architecture obligation |
| FEAT-000010/AC-04 | NOT-IMPLEMENTED | defer: distinct architecture obligation |
| FEAT-000011/AC-01 | NOT-IMPLEMENTED | defer: loyalty |
| FEAT-000011/AC-02 | NOT-IMPLEMENTED | defer: companion |
| FEAT-000012/AC-01 | NOT-IMPLEMENTED | defer: backpack custody |
| FEAT-000012/AC-02 | NOT-IMPLEMENTED | defer: backpack |
| FEAT-000013/AC-01 | NOT-IMPLEMENTED | defer: active deployment |
| FEAT-000013/AC-02 | NOT-IMPLEMENTED | 54 (coarse tier boundary only) |
| FEAT-000014/AC-01 | PARTIAL | 03 (no durable reload) |
| FEAT-000014/AC-02 | PARTIAL | 03,55 (no rescue) |
| FEAT-000014/AC-03 | NOT-IMPLEMENTED | defer: distinct architecture obligation |
| FEAT-000014/AC-04 | PARTIAL | 03 (runtime only) |
| FEAT-000015/AC-01 | NOT-IMPLEMENTED | defer: combat |
| FEAT-000015/AC-02 | NOT-IMPLEMENTED | defer: warfare |
| FEAT-000016/AC-01 | PARTIAL | 54 |
| FEAT-000016/AC-02 | PARTIAL | 54 (supported tiers only) |
| FEAT-000016/AC-03 | PARTIAL | 54 (individual/cohort only) |
| FEAT-000016/AC-04 | PARTIAL | 38,54,55 (fixture snapshot only) |
| FEAT-000017/AC-01 | PARTIAL | 53,56 |
| FEAT-000017/AC-02 | PARTIAL | 53,55,56 (no durable recovery) |
| FEAT-000017/AC-03 | NOT-IMPLEMENTED | defer: distinct architecture obligation |
| FEAT-000018/AC-01 | PARTIAL | 49,50,51,55 |
| FEAT-000018/AC-02 | PARTIAL | 49,50,51,52,55 |
| FEAT-000018/AC-03 | PARTIAL | 07,15,28,49,50,51,52,55 |
| FEAT-000019/AC-01 | PARTIAL | 46 (no lifecycle completion) |
| FEAT-000019/AC-02 | PARTIAL | 46,61 (provisional profile boundary) |
| FEAT-000019/AC-03 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000019/AC-04 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000019/AC-05 | PARTIAL | defer: distinct architecture obligation |
| FEAT-000020/AC-01 | NOT-IMPLEMENTED | defer: progression |
| FEAT-000020/AC-02 | NOT-IMPLEMENTED | defer: stewardship |

## Triple-check result
| Pass | Result | Check |
|---|---|---|
| Structure | PASS | 16 unique plan sections, 64 unique consecutive MIC acceptance IDs, 8 groups × 8; all sections and RB-M01–14 referenced; no orphan plan or unknown RB reference. |
| Architecture and adversarial review | PASS for planning only | Kept one existing selector; corrected legacy jitter range distinction; added generation-safe lease, physical resource key across colonies, explicit capability/trait gate, bounded diffusion staging and global capacity, fixed TTL and rejection semantics, continuation limits, no unbounded callback claims; no scientific calibration or durable rollback claimed. Deferred full fidelity, real navigation/biology and gameplay. |
| Evidence and scope | PASS for record consistency; operational gates open | 590 unique legacy entries, all 590 open; 82 distinct catalog IDs with prior statuses retained; exact baseline CI confirmed success; main and integrated baseline unchanged at initial read; no execution of new acceptance tests. Final issue readback and ref check follow publication. |

## Required next steps before implementation
- Owner ratifies this exact planning issue revision and explicitly authorizes implementation on a separate v0.0.3 branch from the verified integrated baseline; do not touch main.
- Resolve real A.R.C.H. lifecycle refresh via supported native procedure, without fabricated authority; reconcile Provenistem/CodeStack/Lydite/Veraphify against the planned scope through verified native capabilities; record actual gaps rather than inventing receipts.
- Reconfirm exact source pin and toolchain, establish dependency-ordered work packages and actual test cases. Run the future acceptance suite on free public runners only; retain previous regressions.
- Require exact candidate execution receipts and final merge review separately; no auto merge/release. Keep all 590 legacy obligations open unless separate verified clause-level disposition is authorized.

This is a planning artifact, not a freeze or release clearance.
