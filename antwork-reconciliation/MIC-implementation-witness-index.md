# MIC individual acceptance witness index

Candidate source review, not approval. Frozen setup and expected results remain in `docs/architecture/mic-v0.0.3/MIC-planning-matrix.json`. The index covers 90 independent gates and 12 extension assertions; the 18 aliases remain linked in the frozen matrix, not counted as independent. W = candidate executable witness, P = explicitly incomplete witness/implementation, U = unverified or missing direct witness, CI = exact candidate external verification required. No W or CI row is promoted by this document; inspect fresh logs, completeness and exact source before release clearance. No legacy obligations are closed.

| ID | Class | Source review and remaining evidence |
|---|---|---|
| 001 | Independent | P:behavior, cycle — transition budget and successful execution; no full transition sequence oracle |
| 002 | Independent | P:behavior — illegal and terminal rejection; protected digest absent |
| 003 | Independent | P:integrated — terminal and unload separately; death with live claim/request twice not exercised |
| 004 | Independent | P:behavior — stale planner; waiting state cleanup not fully exercised |
| 005 | Independent | U:No direct forbidden biological mutation request oracle |
| 006 | Independent | P:cycle — replay sequence digest; not canonical full FSM bytes |
| 007 | Independent | P:behavior — fifth transition rejected; continuation oracle missing |
| 008 | Independent | P:cycle — inspector isolation; illegal-edge reason not recorded |
| 009 | Independent | W:behavior — failure short circuits sequence |
| 010 | Independent | W:plannerAlternatives — selector visits failed first then succeeds and stops; goal is isolated in one cursor |
| 011 | Independent | U:No false-condition mutation oracle |
| 012 | Independent | P:behavior — RUNNING resumes same leaf; integrated once-only commit not paired with RUNNING |
| 013 | Independent | P:behavior, coordination — cancellation/lease separately, stale response integration absent |
| 014 | Independent | P:behavior — shared graph rejected; depth boundary not exercised |
| 015 | Independent | U:64/65 and >32 visits not directly verified |
| 016 | Independent | U:Registry-order traversal not directly compared |
| 017 | Independent | P:contracts — queen/dead/emergency gate; unsupported/nonadult/high-demand combinations absent |
| 018 | Independent | P:contracts — max/zero/need score and baseline suite; all boundary combinations absent |
| 019 | Independent | P:contracts — reversed input order; precise ranked ties absent |
| 020 | Independent | P:plannerAlternatives — no eligible safe fallback yields no intent; empty/all-failed selector setup missing |
| 021 | Independent | U:Explicit expressed-trait delta and capability test missing |
| 022 | Independent | P:contracts — emergency veto; demand delta oracle absent |
| 023 | Independent | P:contracts — negative and duplicate; upper/null/diagnostic variants absent |
| 024 | Independent | U:Full trace-factor reconstruction not verified |
| 025 | Independent | W:plannerAlternatives — cost 6 beats 9, prerequisite chain, no effect API |
| 026 | Independent | P:plannerAlternatives — negative cost rejected; missing-prereq fixture not explicit |
| 027 | Independent | W:plannerAlternatives — 8 steps success, 9 impossible |
| 028 | Independent | P:plannerAlternatives — slice 17 rejected; expanded/frontier saturation not exercised |
| 029 | Independent | W:behavior, plannerAlternatives — impossible and deadline-20 exhaustion |
| 030 | Independent | P:behavior — stale revision; cached lease cleanup missing |
| 031 | Independent | W:plannerAlternatives — integrated deadline, eligible WAIT_SAFE vs no eligible fallback |
| 032 | Independent | P:plannerAlternatives — canonical reverse order and expansion count; equal-cost random order not explicit |
| 033 | Independent | P:coordination — base and threshold; crowd=8 not tested |
| 034 | Independent | P:coordination — 566/46 diffusion; blocked neighbor variant absent |
| 035 | Independent | P:coordination — cross-dimension zero; colony and negative chunk edge absent |
| 036 | Independent | P:RouteNetwork and ScopedSignals caps exist; full saturation and loss oracle absent |
| 037 | Independent | P:coordination — 17 discoveries; 9 outcomes/129 colony entries absent |
| 038 | Independent | P:coordination, resilience — TTL, restore, route invalidation; corrupt fixture not tested |
| 039 | Independent | P:coordination — +500 capped; failure floor and stale/cancel combined absent |
| 040 | Independent | U:Two-scope memory feedback and independent demand oracle absent |
| 041 | Independent | P:coordination — valid demand; invalid priorities/scope not individually executed |
| 042 | Independent | P:coordination, changing — two holders same scope; cross-colony contention missing |
| 043 | Independent | P:coordination — expiry 39/40 vs 139/140 equivalent; stale generation denied |
| 044 | Independent | P:coordination, resilience — old token denied, unload release; full death/cancel and saturation absent |
| 045 | Independent | U:Protected inherited/expressed digest oracle absent |
| 046 | Independent | P:contracts — queen denied; synthetic profile and soldier cases absent |
| 047 | Independent | P:foundation regression plus Snapshot identity check; forged demand witness missing |
| 048 | Independent | P:integrated — fixture reporting and claim; protected digest comparison absent |
| 049 | Independent | P:scheduler — 256 ants for 32 ticks; 10k/64 scopes and exact nested charges absent |
| 050 | Independent | P:resilience — critical cleanup drains; saturation and priority trace not fully tested |
| 051 | Independent | P:bounded queues and 64 trace cap; flood counters and critical digest absent |
| 052 | Independent | P:coordination — one request; cap 129/32 and timeout variants absent |
| 053 | Independent | P:coordination — duplicate result; late/forged/cross-dimension variants absent |
| 054 | Independent | U:Coarse accounting protected digest and transition replay absent |
| 055 | Independent | P:critical queue backpressure and fail-stop code; saturation and injected commit failures absent |
| 056 | Independent | P:cycle — duplicate receipt denied; client/reentrancy adversarial tests absent |
| 057 | Independent | P:cycle — same-seed replay; unrelated RNG domain variation absent |
| 058 | Independent | CI:Exact 185 foundation and MIC tests, pending fresh CI |
| 059 | Independent | CI:Exact baseline GameTests pending fresh CI |
| 060 | Independent | P:integrated, changing — report/claim/emergency; full joined trace and stale result absent |
| 061 | Independent | CI:Static LAW-001 scan and dedicated server probe pending fresh CI |
| 062 | Independent | CI:Two isolated JAR builds pending fresh CI |
| 063 | Independent | U:Fresh five-tool native reconciliation not yet verified |
| 064 | Independent | CI:Frozen CSV/catalog blob/history comparison required on exact candidate |
| 065 | Extension | U:Threshold recruitment, above/below two workers not verified |
| 066 | Independent | P:integrated — successful report deposits; duplicate, failed and headroom variants not paired |
| 068 | Independent | P:changing — revisions/blocked targets; explicit depleted resource and old trail decay absent |
| 069 | Independent | P:contracts — radius/provenance; disjoint simultaneous workers not tested |
| 070 | Independent | P:contracts — local 4/5; scoped-report and forbidden query variant absent |
| 071 | Extension | P:contracts — expiry; future/revision mismatch variants absent |
| 072 | Extension | P:resilience — matching route invalidation and independent edge preserved; movement commit oracle absent |
| 074 | Independent | P:integrated — unload releases; death and same-demand next worker paired test absent |
| 076 | Extension | U:Demand remains with no resource, safe eligibility and expiry joined case absent |
| 077 | Independent | P:changing — blocked route and alternatives progress; per-ant permitted epoch trace absent |
| 080 | Extension | P:changing — receipts and custody counters; complete causal trace not exported |
| 083 | Independent | P:MechanicalBrain — commitment and 20-tick decision code; exact 119/120 oracle absent |
| 084 | Independent | P:MechanicalBrain — 500 hysteresis code; exact 5499/5500 oracle absent |
| 085 | Independent | P:MechanicalBrain — cooldown code; exact 139/140 oracle absent |
| 086 | Independent | P:RetryWindow — failure count and backoff; fresh observation requirement after third not enforced |
| 087 | Independent | P:resilience — 100/120/160 then 240; fresh eligibility after expiry not fully verified |
| 088 | Independent | P:resilience — attempts cap; outcome/step-specific key and recovery-once oracle incomplete |
| 089 | Extension | P:changing — contention with alternatives; critical backlog-drained combined oracle absent |
| 090 | Independent | P:MechanicalBrain — progress timeout code; RUNNING control at 39/40 absent |
| 095 | Independent | P:scheduler — rotating ready cursor; every continuously ready ant within 256 ticks not asserted |
| 097 | Independent | U:Independent seeded expression setup and changed-seed oracle absent |
| 098 | Extension | P:Traits constructor enforces bounds; optional neutral and negative/upper tests absent |
| 100 | Extension | P:contracts — nonworker/death; authority-driven adult transitions not exercised |
| 101 | Extension | P:coordination — positive confidence; task-specific negative and stale variants missing |
| 104 | Independent | U:Two-worker expressed affinity utility delta absent |
| 105 | Independent | P:endurance, changing — 1200 ticks and digest; all caps/conservation not independently measured |
| 106 | Independent | P:endurance — 12000 wait-only ticks, lacks complete cap/conservation checks |
| 107 | Independent | P:changing — 72000 changing route obstruction/demand and digest; full caps/recovery counters absent |
| 108 | Independent | P:endurance — 576000 wait-only, complete invariant checks missing |
| 109 | Independent | P:endurance — 1728000 fixed 16-ant wait-only; timing/high-water missing |
| 110 | Extension | P:changing — claim count, cleanup; memory/field high-water not recorded |
| 111 | Extension | U:Protected population/custody/nutrition digest checkpoint oracle absent |
| 112 | Independent | P:changing — final digest reproducible; periodic checkpoint hashes absent |
| 113 | Extension | U:Invalid profile capability/trait/version witness absent |
| 114 | Independent | U:Two synthetic profiles sharing same execution engine witness absent |
| 116 | Independent | U:Profile switchover with stale intent witness absent |
| 117 | Independent | P:changing — four worker reports/claims/failures; four nonexclusive objectives and denominators absent |
| 119 | Independent | U:Two fixed engineering configuration comparison missing |

Release clearance: HOLD. The scheduler’s optional reservation remains conservative rather than precise nested accounting. Native evidence reconciliation and owner release approval remain separate gates.
