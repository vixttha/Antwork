# AntWork v0.0.3 planned acceptance cases — NOT RUN

90 independent gates; 12 additional checks extend existing cases (listed after table), 18 aliases refer to existing cases. No execution receipts exist. See GitHub issue #3 and Provenistem MIC-planning-matrix.json.

| Case | Area | Priority | Suggested implementation | Expected outcome |
|---|---|---|---|---|
| MIC-AC-001 | Mechanical Intelligence Core | P0 | Start IDLE; supply valid snapshot, plan and accepted leaf across ticks. | Only legal edges in P-02; max four transitions per tick; eventual IDLE after completion. |
| MIC-AC-002 | Mechanical Intelligence Core | P0 | Force IDLE→EXECUTING without planning/cache and TERMINAL→IDLE. | Both rejected, original state and authoritative digest unchanged. |
| MIC-AC-003 | Mechanical Intelligence Core | P0 | Signal authoritative death twice while EXECUTING with claim and request. | TERMINAL once; clean matching claims/requests once; no later intents. |
| MIC-AC-004 | Mechanical Intelligence Core | P0 | Invalidate revision while WAITING. | RECOVERING, matching cleanup, then IDLE on next valid tick; stale response ignored. |
| MIC-AC-005 | Mechanical Intelligence Core | P0 | Send behavioral transition asking to alter injury, life stage or caste. | Rejected; biological snapshot unchanged. |
| MIC-AC-006 | Mechanical Intelligence Core | P0 | Replay same snapshots, seed and event order twice. | Byte-identical canonical state transition sequence. |
| MIC-AC-007 | Mechanical Intelligence Core | P0 | Arrange a chain needing five transitions in one tick. | At most four; continuation persists and next tick advances, no duplicate intent. |
| MIC-AC-008 | Mechanical Intelligence Core | P0 | Inspect illegal edge and legal edge with inspector enabled. | Both reason codes present; inspector cannot write to FSM; disabled run same state. |
| MIC-AC-009 | Mechanical Intelligence Core | P0 | Sequence children success, failure, success. | Only first two visited; returns FAILURE. |
| MIC-AC-010 | Mechanical Intelligence Core | P0 | Selector inside one goal: failure, success, unvisited leaf. | Second succeeds; third not visited; goal unchanged. |
| MIC-AC-011 | Mechanical Intelligence Core | P0 | False read-only condition before ACTION. | Action not called; no intent or state mutation. |
| MIC-AC-012 | Mechanical Intelligence Core | P0 | Action returns RUNNING then SUCCESS on next tick. | Cursor resumes leaf; prior successful child not repeated; one intent committed. |
| MIC-AC-013 | Mechanical Intelligence Core | P0 | Cancel running leaf twice after lease invalidation. | Exactly one cancellation and matching release; no stale later commit. |
| MIC-AC-014 | Mechanical Intelligence Core | P0 | Compile depth 8 and depth 9 trees plus cyclic node graph. | Depth 8 accepted; depth 9 and cyclic graph rejected before runtime. |
| MIC-AC-015 | Mechanical Intelligence Core | P0 | Compile 64 and 65 nodes; execute valid tree needing >32 visits. | 64 accepted, 65 rejected; at most 32 visits/tick, continuation retained. |
| MIC-AC-016 | Mechanical Intelligence Core | P0 | Run same tree with varied insertion order of registry entries. | Same canonical traversal, leaf results, intent sequence. |
| MIC-AC-017 | Mechanical Intelligence Core | P0 | Dead/nonadult/unsupported caste or high-demand ineligible forage candidate vs eligible safe candidate. | Ineligible never wins; terminal no intent; biological eligibility wins over score. |
| MIC-AC-018 | Mechanical Intelligence Core | P0 | Evaluate all terms 10000, all 0, N-only 10000, and boundary terms. | Scores 10000,0,4500 respectively in fixture; integrated range 0..10000; legacy API behavior preserved. |
| MIC-AC-019 | Mechanical Intelligence Core | P0 | Equal score: different ranks; then equal rank reversed input order. | Lower rank wins; exact tie canonical first in both orders. |
| MIC-AC-020 | Mechanical Intelligence Core | P0 | No candidates or all fail gates. | Empty selection; WAIT_SAFE only if independently eligible, no implicit action. |
| MIC-AC-021 | Mechanical Intelligence Core | P0 | Vary expressed T from 0 to 10000 with fixed others; forbidden capability high T. | Delta 500 bp; no mutation of inherited traits; forbidden remains ineligible. |
| MIC-AC-022 | Mechanical Intelligence Core | P0 | Set D from 0 to 10000; set emergency veto with competing trail. | Delta 2500 bp when eligible; emergency makes non-survival ineligible. |
| MIC-AC-023 | Mechanical Intelligence Core | P0 | Supply negative, >10000, null required field, duplicate candidate key. | Reject invalid snapshot/candidate before selector; no commit; typed diagnostic. |
| MIC-AC-024 | Mechanical Intelligence Core | P0 | Compare selected action against emitted score factors, priority and rejection list. | Trace reproduces selection exactly; 16 entry cap; no gameplay mutation. |
| MIC-AC-025 | Mechanical Intelligence Core | P0 | Fixture goal requires observe→claim→inspect; costs 1,2,3 vs alternate cost 9. | Returns legal cost-6 plan when within bounds; no effects during planning. |
| MIC-AC-026 | Mechanical Intelligence Core | P0 | Remove prerequisite or give invalid/negative cost. | No illegal plan; invalid definition rejected; state unchanged. |
| MIC-AC-027 | Mechanical Intelligence Core | P0 | Fixture requiring 8 then 9 actions. | 8 allowed; 9 cannot be returned; explicit bounded failure. |
| MIC-AC-028 | Mechanical Intelligence Core | P0 | Graph of >128 expanded states and >256 frontier entries; slice >16. | Expansion/frontier/slice caps respected; failure or bounded continuation; no false SUCCESS. |
| MIC-AC-029 | Mechanical Intelligence Core | P0 | Unreachable goal and deadline 20 ticks. | Typed no-plan/exhaustion/deadline; no search beyond deadline. |
| MIC-AC-030 | Mechanical Intelligence Core | P0 | Invalidate plan prerequisites or lease while cached. | Drop plan before effect; cleanup and replan only after valid snapshot. |
| MIC-AC-031 | Mechanical Intelligence Core | P0 | Exhaust planner; safe fallback eligible then ineligible. | WAIT_SAFE intent in first case only; second emits none; no repeated same-tick search. |
| MIC-AC-032 | Mechanical Intelligence Core | P0 | Equal-cost alternative actions with randomized input definition order. | Same plan and expansion trace after canonical ordering. |
| MIC-AC-033 | Mechanical Intelligence Core | P0 | Deposit base 1000 at empty cell, quality>=3000, crowd=0; repeat below threshold and crowd=8. | First adds 1000, latter zero; prior behavior retained; no negative intensity. |
| MIC-AC-034 | Mechanical Intelligence Core | P0 | Single 1000 cell decay epoch 250; four loaded empty neighbors. | Post-decay 750; 46 each neighbor, source 566; total 750; blocked neighbor share stays. |
| MIC-AC-035 | Mechanical Intelligence Core | P0 | Deposit in colony A/dim X at chunk edge and sample A/X adjacent, B/X, A/Y. | Only same-scope valid diffusion visible; foreign scope zero; negative coordinate boundary deterministic. |
| MIC-AC-036 | Mechanical Intelligence Core | P0 | Exceed per-scope/global field and route caps; fill scope registry; force saturation. | Counts never exceed caps, deterministic evict/reject; explicit loss; no cross-scope eviction or leak. |
| MIC-AC-037 | Mechanical Intelligence Core | P0 | Insert 17 discoveries, 9 outcomes, 129 colony entries. | 16/8/128 maxima respected; expired-first eviction then defined tie order. |
| MIC-AC-038 | Mechanical Intelligence Core | P0 | Read just before and at TTL; round-trip versioned fixture snapshot; corrupt fixture. | Expires exactly at TTL, read doesn't extend; valid digest preserved, malformed rejected; route invalidation works. |
| MIC-AC-039 | Mechanical Intelligence Core | P0 | Confidence 9800 success, 300 failure; stale or cancelled response. | 10000, 0 respectively; stale/cancel unchanged; inherited data immutable. |
| MIC-AC-040 | Mechanical Intelligence Core | P0 | Observe same resource in two colony/dimension scopes; apply feedback only one. | Other scope unchanged; no feedback from noncommitted intents; demand remains independent. |
| MIC-AC-041 | Mechanical Intelligence Core | P0 | Publish demand priority 10001, expired, wrong colony, then valid. | First three excluded without mutation; valid supplies D only. |
| MIC-AC-042 | Mechanical Intelligence Core | P0 | Two ants including different colonies claim same physical target simultaneously. | One commit/holder only, loser no custody; stable order. |
| MIC-AC-043 | Mechanical Intelligence Core | P0 | Claim at tick 100 lease 40; check 139,140; reclaim. | Valid 139, expired 140, new token; stale prior token denied. |
| MIC-AC-044 | Mechanical Intelligence Core | P0 | Cancel/death/unload twice; retry stale same-holder release after reacquire. | Matching release once; new token preserved; active claims bounded at 1024. |
| MIC-AC-045 | Mechanical Intelligence Core | P0 | Attempt to mutate trait snapshot through brain and trace; then compare original. | Immutable; identical inherited/expressed input digest; no inheritance computation. |
| MIC-AC-046 | Mechanical Intelligence Core | P0 | Species 001 soldier, queen forage, synthetic profile denies forage, trait=10000. | All forbidden actions ineligible; no unsupported caste or second brain. |
| MIC-AC-047 | Mechanical Intelligence Core | P0 | AntId colonyValue disagrees with ColonyId; forged demand targets foreign membership. | Reject before reservation; no ledger/state effects; baseline identity regression retained. |
| MIC-AC-048 | Mechanical Intelligence Core | P0 | Run colony-work and forage fixture reporting to completion. | Population, nutrition, inventory and ownership digests unchanged; only fixture report/lease state. |
| MIC-AC-049 | Mechanical Intelligence Core | P0 | Run 10k logical ticks at 256 active ants and 64 scopes with saturated work. | Each tick ≤4096 charged units, per-agent ≤128, ≤64 decisions; output timing/heap distributions, not hardware SLA. |
| MIC-AC-050 | Mechanical Intelligence Core | P0 | Queue optional first, then accepted critical lifecycle and lease cleanup. | Critical processed before optional, reserved capacity honored, no silent critical drops. |
| MIC-AC-051 | Mechanical Intelligence Core | P0 | Flood optional queues/trace requests beyond caps. | Defer/drop with counters, critical digest unaffected; no arbitrary callback in new hot path. |
| MIC-AC-052 | Mechanical Intelligence Core | P0 | 129 pending nav requests, >32 units per tick, blocked/unloaded target, deadline. | At most128 outstanding and one/ant; ≤32 units, rejection/failure/timeout; no movement mutation. |
| MIC-AC-053 | Mechanical Intelligence Core | P0 | Deliver late, duplicate, forged revision and cross-dimension nav result. | Reject all; valid current result at most one commit. |
| MIC-AC-054 | Mechanical Intelligence Core | P0 | Exercise supported individual↔cohort accounting repeatedly; schedule nonindividual. | Conserve protected identity/custody/population; no individual intent at coarse fidelity. Other transitions explicitly deferred. |
| MIC-AC-055 | Mechanical Intelligence Core | P0 | Saturate critical queue then quiesce; inject precommit failure and unknown-effect exception. | Producer backpressure; accepted work drains once after saturation; precommit leaves unchanged; unknown-effect fail-stop retains evidence, no blind replay. |
| MIC-AC-056 | Mechanical Intelligence Core | P0 | Client or reentrant callback attempts mutation; duplicate transaction ID and stale revision. | Denied; current server commit at most once; no client authority. |
| MIC-AC-057 | Mechanical Intelligence Core | P0 | Run P-15 scenario replay twice, same fixture inputs/seed/scheduler; add unrelated RNG domain. | Canonical digests equal; unrelated RNG stream doesn't affect decisions. |
| MIC-AC-058 | Mechanical Intelligence Core | P0 | Run exact baseline 185 unit scenarios plus new MIC tests at candidate commit. | All baseline 185 pass (no deletion/weakening) and all applicable new executable tests pass; report exact counts. |
| MIC-AC-059 | Mechanical Intelligence Core | P0 | Run baseline three Fabric GameTests at candidate commit. | All three pass unchanged; no skipped assertions; record run and logs. |
| MIC-AC-060 | Mechanical Intelligence Core | P0 | Headless integration: observation→trail→demand→contention→emergency→terminal/stale result. | Single selector and one intent/ant/tick, no duplicate custody, terminal no action, exact event trace. |
| MIC-AC-061 | Mechanical Intelligence Core | P0 | Review runtime source/dependency graph and start dedicated offline headless server (after dependencies available). | No prohibited model/inference hooks or external AI services in gameplay, server ready, no paid runner. |
| MIC-AC-062 | Mechanical Intelligence Core | P0 | Build twice from same commit/pinned inputs in isolated clean workdirs. | Identical SHA-256 JARs; exact runner/toolchain recorded; no version bump outside authorized branch. |
| MIC-AC-063 | Mechanical Intelligence Core | P0 | Run supported native CodeStack/Provenistem/Lydite/Veraphify procedures and A.R.C.H. refresh; read back records. | Exact commit, actual validation receipts; no fabricated authority; any unsupported/missing evidence blocks clearance. |
| MIC-AC-064 | Mechanical Intelligence Core | P0 | Compare canonical obligation CSV and existing 82 acceptance IDs with verified baseline; inspect git diff/history. | 590 unique unchanged legacy open, 82 separate historical rows retained, 64 distinct new tests; main/history untouched; no implied obligation closure. |
| MIC-AC-066 | Mechanical Intelligence Core | P0 | Successful report by worker with base 1000; repeat distinct verified report; compare failed/cancelled one. | Only successful distinct report deposits; saturation/headroom rules apply, duplicate report no effect. |
| MIC-AC-068 | Mechanical Intelligence Core | P0 | Authoritative observed resource becomes depleted; old trail and demand still present. | Resource goal invalid immediately on relevant snapshot; no new successful deposit; old trail decays normally. |
| MIC-AC-069 | Mechanical Intelligence Core | P0 | Two workers have disjoint local targets, same fixture scope; replay. | Each may choose only own visible/valid communicated targets; independent exploration streams reproducible. |
| MIC-AC-070 | Mechanical Intelligence Core | P0 | Adapter fixture observation radius 4 Manhattan cells; targets at 4 and 5, unobserved query attempted. | Only radius≤4 local targets or valid scoped reports permitted; no omniscient query. |
| MIC-AC-074 | Mechanical Intelligence Core | P0 | Holder dies; second eligible worker has valid demand and can schedule. | Matching lease released/expired before second claims; no duplicate custody; demand persists if still valid. |
| MIC-AC-077 | Mechanical Intelligence Core | P0 | Known route blocked; fixture contains a second observed reachable target. | Invalidate first and try alternative only at next permitted epoch; no teleport, no global map. |
| MIC-AC-083 | Mechanical Intelligence Core | P0 | Commit at tick 100; challenger valid with high score at tick 119 and 120. | No ordinary switch before 120; at 120 evaluate using hysteresis; invalidation/terminal exempt. |
| MIC-AC-084 | Mechanical Intelligence Core | P0 | Eligible incumbent score 5000; challengers 5499 and 5500 at permitted epoch. | Retain for 5499; switch for 5500; hard gate always superior. |
| MIC-AC-085 | Mechanical Intelligence Core | P0 | Switch away from eligible goal at tick 120; challenger becomes old goal at 139 and 140. | Ordinary return blocked before 140; allowed at 140 if score passes; emergency exempt. |
| MIC-AC-086 | Mechanical Intelligence Core | P0 | Same ant/goal/target/relevant revision fails three times. | Three attempts max for same failure key until new relevant observation/revision or fresh expiry; fallback. |
| MIC-AC-087 | Mechanical Intelligence Core | P0 | Attempts fail at 100,120,160 (no invalidation). | Retry delays at least 20 then 40 ticks; after third block for 80 ticks then fresh eligibility only. |
| MIC-AC-088 | Mechanical Intelligence Core | P0 | Same goal/target+plan step+relevant revision+outcome repeated 3 verified failures. | Counter saturates at 3; recovery once; no extra same-tick selector. |
| MIC-AC-090 | Mechanical Intelligence Core | P0 | Running plan makes no verified progress for 40 ticks; fresh progress before threshold in control. | Cancel at 40; control resets progress timestamp only on verified progress; deadlines still apply. |
| MIC-AC-095 | Mechanical Intelligence Core | P0 | 256 eligible ants, no permanent critical saturation; rotate active ready cursors. | Every continuously ready ant served within 256 eligible scheduler ticks under controlled workload; report any starvation. |
| MIC-AC-097 | Mechanical Intelligence Core | P0 | Fixture assigns expressed traits from explicit independent seeded setup stream, same and changed seed. | Identical seeded setup reproducible; different seeds may differ; no inheritance generation or runtime mutation. |
| MIC-AC-104 | Mechanical Intelligence Core | P0 | Two eligible workers with different valid expressed exploration affinities and same candidate context. | Expected utility variation exactly P-04; deterministic, no caste change. |
| MIC-AC-105 | Mechanical Intelligence Core | P0 | Run 1200 logical ticks seeded fixture. | All per-tick caps, conservation and no duplicate commits hold; report hash. |
| MIC-AC-106 | Mechanical Intelligence Core | P0 | Run 12000 logical ticks seeded fixture. | Same invariants through longer sequence; no permanent saturation assumed. |
| MIC-AC-107 | Mechanical Intelligence Core | P0 | Run 72000 logical ticks with periodic route and demand changes. | Same invariants; bounded recovery and counters; report digest. |
| MIC-AC-108 | Mechanical Intelligence Core | P0 | Run 576000 logical ticks, fixed fixture seed and workload; free runner timeout bounded. | Same invariants and cap checks; timeout is blocked not pass. |
| MIC-AC-109 | Mechanical Intelligence Core | P0 | Run 1728000 logical ticks, fixed fixture 16 ants, 1 scope, bounded workload, free standard runner. | Same invariants; report timing and high-water marks, no real 24h run required. |
| MIC-AC-112 | Mechanical Intelligence Core | P0 | Repeat identical 72000-tick fixture seed/event order. | Canonical final and periodic checkpoint hashes equal; traces/timing excluded. |
| MIC-AC-114 | Mechanical Intelligence Core | P0 | Two synthetic profiles with different allowed behavior tokens use same engine and test adapter. | Same selector/FSM/planner instance type/contract; differing eligible sets only. |
| MIC-AC-116 | Mechanical Intelligence Core | P0 | Profile A accepts behavior; B denies; swap profile revision and replay stale A intent. | B never inherits A cache/lease/eligibility; stale intent rejected. |
| MIC-AC-117 | Mechanical Intelligence Core | P0 | Feasible fixture with 4 nonexclusive discovery objectives and 4 workers, 1200 ticks; one blocked control. | Report completion, switches, duplicates, retries, recovery latency with denominators; all feasible work completes in controlled case; blocked reported, zero violations. |
| MIC-AC-119 | Mechanical Intelligence Core | P0 | Compare two fixed engineering fixture configurations using identical seeds and inputs. | Record metrics/parameters and reproducibility; no biological calibration or automatic tuning claimed. |

## Extended checks and aliases (not standalone cases)
- MIC-AC-65 → MIC-AC-033 (extension): Two eligible workers sample the same scoped trail at threshold 3000; one below threshold. Expected: Only eligible above-threshold worker is recruited; no global assignment.
- MIC-AC-67 → MIC-AC-034 (alias): Existing decay/diffusion oracle. Expected: Same as 34; no separate criterion.
- MIC-AC-71 → MIC-AC-038 (extension): Supply expired observation, future tick and revision mismatch. Expected: Expired/future/stale excluded; never creates eligible target.
- MIC-AC-72 → MIC-AC-038 (extension): Cached route shares a changed edge; independent route unchanged. Expected: Only matching route invalid; no movement committed from invalid memory.
- MIC-AC-73 → MIC-AC-022 (alias): Demand changes utility without overriding gate. Expected: Same as 22.
- MIC-AC-75 → MIC-AC-044 (alias): Reacquire after stale cancellation. Expected: Same as 44.
- MIC-AC-76 → MIC-AC-041 (extension): No resource target in bounded view, demand remains. Expected: No invented resource; WAIT_SAFE only if eligible; demand expires normally.
- MIC-AC-78 → MIC-AC-019 (alias): Equal score conflict with multiple ranked signals. Expected: Same deterministic ties; 22 covers emergency.
- MIC-AC-79 → MIC-AC-035 (alias): Foreign colony/dimension signal. Expected: Same as 35 and 40.
- MIC-AC-80 → MIC-AC-060 (extension): Trace integrated sequence. Expected: Every collective effect traceable to individual accepted intent or authoritative demand, no centralized goal assignment.
- MIC-AC-81 → MIC-AC-060 (alias): One active goal and commit. Expected: Same as 60; 04 covers invalidation.
- MIC-AC-82 → MIC-AC-022 (alias): Emergency invalidates ordinary work. Expected: Same as 22 with 04 cleanup.
- MIC-AC-89 → MIC-AC-055 (extension): Mutual claim contention with feasible alternative and critical backlog drained. Expected: No circular waiting for multiple claims; bounded backoff/release, feasible alternative can progress.
- MIC-AC-91 → MIC-AC-043 (alias): Lease expires exactly at deadline. Expected: Same as 43.
- MIC-AC-92 → MIC-AC-013 (alias): Double cancellation. Expected: Same as 13/44.
- MIC-AC-93 → MIC-AC-031 (alias): Impossible objective fallback. Expected: Same as 31.
- MIC-AC-94 → MIC-AC-003 (alias): Terminal irreversible. Expected: Same as 03.
- MIC-AC-96 → MIC-AC-055 (alias): Critical overload and quiescence. Expected: Same as 55.
- MIC-AC-98 → MIC-AC-023 (extension): Trait 0,10000 and out-of-range; missing optional. Expected: Valid bounds accepted, invalid rejected, neutral fixture value only if absent.
- MIC-AC-99 → MIC-AC-046 (alias): Unsupported behavior cannot be enabled by traits. Expected: Same as 46.
- MIC-AC-100 → MIC-AC-017 (extension): Authority transitions fixture snapshot from nonadult to adult and back incompatible revision. Expected: Brain gates reflect only current authority; no brain-authored developmental change.
- MIC-AC-101 → MIC-AC-039 (extension): Verified task successes/failures update existing M confidence. Expected: Bounded +500/-1000, scoped valid outcome; no new trait dimension.
- MIC-AC-102 → MIC-AC-038 (alias): Experience expires; saturation tested by 39. Expected: Existing 38/39.
- MIC-AC-103 → MIC-AC-045 (alias): Immutable inherited inputs. Expected: Same as 45.
- MIC-AC-110 → MIC-AC-049 (extension): Record high-water memory/field/claim counts during endurance; expire entries. Expected: All P-07/P-08/P-10/P-12 caps hold, no monotonically leaked live objects after quiescence.
- MIC-AC-111 → MIC-AC-054 (extension): At every endurance checkpoint compare protected population/custody/nutrition digests. Expected: No unexplained mutation; per-fixture conservation.
- MIC-AC-113 → MIC-AC-046 (extension): Profile with unknown/duplicate capability or bad trait range/version. Expected: Reject before execution, no dynamic callbacks.
- MIC-AC-115 → MIC-AC-046 (alias): Unsupported capability rejected. Expected: Same as 46.
- MIC-AC-118 → MIC-AC-024 (alias): Trace reconstructs selector score. Expected: Same as 24; 57 covers replay.
- MIC-AC-120 → MIC-AC-058 (alias): Baseline regression unchanged. Expected: Same as 58 and 59.
