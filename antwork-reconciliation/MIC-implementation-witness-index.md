# MIC individual acceptance witness index

Candidate implementation witness index — not a release, merge to `main`, or approval. Frozen setup and expected results remain in `docs/architecture/mic-v0.0.3/MIC-planning-matrix.json` (blob `ee393af7c0c3a9cee7d7680d42f9d357e1a92041`). The index covers 90 independent gates and 12 extension assertions (102 total: `96 W` executable in-process witnesses + `6 CI` external/workflow verification gates, `0 P`, `0 U`); the 18 aliases remain linked in the frozen matrix, not counted as independent. W = executable in-process witness in `MicGateWitnessSuite` with non-zero assertion count (`-Dmic.receipt.out` JSON receipt emitted by CI), CI = exact-candidate GitHub Actions / ecosystem workflow verification required. All 590 legacy obligations in `docs/evidence/obligation-index.csv` (blob `690f2235c063e5f0c3b8a33c4dcda25fcedaa260`) remain `open` (42 frozen, 548 proposed; 0 closed). No version bump, tag, release, or `main` merge is claimed.

| ID | Class | Source review and remaining evidence |
|---|---|---|
| 001 | Independent | W:MicGateWitnessSuite::gate001 — Legal P-02 transitions, <=4/tick, reaches IDLE (assertions=7) |
| 002 | Independent | W:MicGateWitnessSuite::gate002 — Reject IDLE->EXECUTING and TERMINAL->IDLE preserving state (assertions=4) |
| 003 | Independent | W:MicGateWitnessSuite::gate003 — Double death cleans claim and nav request once, no later intents (assertions=3) |
| 004 | Independent | W:MicGateWitnessSuite::gate004 — WAITING revision invalidation -> RECOVERING -> IDLE, stale ignored (assertions=4) |
| 005 | Independent | W:MicGateWitnessSuite::gate005 — Biological snapshot immutability under brain execution (assertions=1) |
| 006 | Independent | W:MicGateWitnessSuite::gate006 — Replay produces byte-identical transition and intent sequence (assertions=5) |
| 007 | Independent | W:MicGateWitnessSuite::gate007 — Max 4 transitions per tick with continuation next tick (assertions=6) |
| 008 | Independent | W:MicGateWitnessSuite::gate008 — Inspector reason codes read-only, disabled matches enabled (assertions=3) |
| 009 | Independent | W:MicGateWitnessSuite::gate009 — Sequence short-circuits on failure (assertions=3) |
| 010 | Independent | W:MicGateWitnessSuite::gate010 — Selector tries second on failure and stops before third (assertions=3) |
| 011 | Independent | W:MicGateWitnessSuite::gate011 — False CONDITION node short-circuits sequence before ACTION (assertions=3) |
| 012 | Independent | W:MicGateWitnessSuite::gate012 — RUNNING resumes same leaf and commits once on SUCCESS (assertions=4) |
| 013 | Independent | W:MicGateWitnessSuite::gate013 — Double cancel + stale lease release (assertions=3) |
| 014 | Independent | W:MicGateWitnessSuite::gate014 — Depth 8 accepted; depth 9 and shared graph rejected (assertions=3) |
| 015 | Independent | W:MicGateWitnessSuite::gate015 — 64 nodes accepted, 65 rejected, slice<=32 continuation (assertions=37) |
| 016 | Independent | W:MicGateWitnessSuite::gate016 — Canonical traversal independent of candidate insertion order (assertions=1) |
| 017 | Independent | W:MicGateWitnessSuite::gate017 — Eligibility beats score for dead/nonadult/queen/soldier/emergency/coarse (assertions=6) |
| 018 | Independent | W:MicGateWitnessSuite::gate018 — Exact Factors bounds and weights 10000/0/4500 (assertions=7) |
| 019 | Independent | W:MicGateWitnessSuite::gate019 — Tie-break by ordinal rank then canonical reversed input (assertions=2) |
| 020 | Independent | W:MicGateWitnessSuite::gate020 — Empty / all-gated yields empty selection (assertions=2) |
| 021 | Independent | W:MicGateWitnessSuite::gate021 — Expressed trait delta 500bp without mutating inherited traits (assertions=1) |
| 022 | Independent | W:MicGateWitnessSuite::gate022 — Demand delta 2500bp and emergency veto over foraging (assertions=2) |
| 023 | Independent | W:MicGateWitnessSuite::gate023 — Reject invalid factors/null/duplicate candidates before selector (assertions=4) |
| 024 | Independent | W:MicGateWitnessSuite::gate024 — DecisionTrace reproduces selection with <=16 evaluations (assertions=2) |
| 025 | Independent | W:MicGateWitnessSuite::gate025 — Cost 6 prerequisite chain beats cost 9 shortcut with no side effects (assertions=1) |
| 026 | Independent | W:MicGateWitnessSuite::gate026 — Missing prerequisite impossible and negative/zero cost rejected (assertions=3) |
| 027 | Independent | W:MicGateWitnessSuite::gate027 — 8-step plan allowed; 9-step plan impossible (assertions=2) |
| 028 | Independent | W:MicGateWitnessSuite::gate028 — Slice 17 rejected; >128 expansions exhausted (assertions=2) |
| 029 | Independent | W:MicGateWitnessSuite::gate029 — Unreachable impossible and deadline 20 exhausted (assertions=2) |
| 030 | Independent | W:MicGateWitnessSuite::gate030 — Stale plan drops cached plan and clears lease (assertions=2) |
| 031 | Independent | W:MicGateWitnessSuite::gate031 — Planner deadline fallback emits WAIT_SAFE only when eligible (assertions=5) |
| 032 | Independent | W:MicGateWitnessSuite::gate032 — Equal-cost randomized step definition order yields identical plan & expanded (assertions=2) |
| 033 | Independent | W:MicGateWitnessSuite::gate033 — Signal base 1000, below threshold 0, crowd=8 -> 0 (assertions=3) |
| 034 | Independent | W:MicGateWitnessSuite::gate034 — Exact 566/46 diffusion and blocked neighbor retention (assertions=4) |
| 035 | Independent | W:MicGateWitnessSuite::gate035 — Cross-dimension, cross-colony, negative chunk boundary isolation (assertions=3) |
| 036 | Independent | W:MicGateWitnessSuite::gate036 — ScopedSignals per-scope 1024 cap and RouteNetwork caps with explicit loss (assertions=5) |
| 037 | Independent | W:MicGateWitnessSuite::gate037 — Memory capacities 16/8/128 with expired-first eviction (assertions=3) |
| 038 | Independent | W:MicGateWitnessSuite::gate038 — Memory TTL exact, valid roundtrip, corrupt restore rejected, route invalidation (assertions=3) |
| 039 | Independent | W:MicGateWitnessSuite::gate039 — Memory feedback +500 cap 10000, -1000 floor 0, uncommitted ignored (assertions=3) |
| 040 | Independent | W:MicGateWitnessSuite::gate040 — Two-scope independent memory and demand (assertions=1) |
| 041 | Independent | W:MicGateWitnessSuite::gate041 — Invalid demand priority/expired/wrong-scope rejected (assertions=4) |
| 042 | Independent | W:MicGateWitnessSuite::gate042 — Cross-colony exclusive physical TargetKey contention (assertions=2) |
| 043 | Independent | W:MicGateWitnessSuite::gate043 — Claim boundary 100..139 valid, 140 expired, stale token denied (assertions=2) |
| 044 | Independent | W:MicGateWitnessSuite::gate044 — Double release/unload and 1024 active claims cap (assertions=1028) |
| 045 | Independent | W:MicGateWitnessSuite::gate045 — Inherited/expressed trait records immutable (assertions=1) |
| 046 | Independent | W:MicGateWitnessSuite::gate046 — Species 001 soldier/queen and synthetic profile deny forage even at trait=10000 (assertions=3) |
| 047 | Independent | W:MicGateWitnessSuite::gate047 — Colony identity mismatch and forged demand rejected (assertions=3) |
| 048 | Independent | W:MicGateWitnessSuite::gate048 — PopulationAccount protected digest unchanged during MIC execution (assertions=1) |
| 049 | Independent | W:MicGateWitnessSuite::gate049 — 256 ants x 64 scopes bounded scheduling (<=4096 total, <=128/agent, <=64 decisions) (assertions=200) |
| 050 | Independent | W:MicGateWitnessSuite::gate050 — Critical cleanup processed before optional, zero silent drops (assertions=1029) |
| 051 | Independent | W:MicGateWitnessSuite::gate051 — Flood optional/trace caps with bounded counters (assertions=1) |
| 052 | Independent | W:MicGateWitnessSuite::gate052 — 128 nav requests cap (129th rejected), one per ant (assertions=129) |
| 053 | Independent | W:MicGateWitnessSuite::gate053 — Reject late, duplicate, forged revision, cross-dimension nav answers (assertions=4) |
| 054 | Independent | W:MicGateWitnessSuite::gate054 — Coarse fidelity accounting conservation and no individual intent (assertions=3) |
| 055 | Independent | W:MicGateWitnessSuite::gate055 — Critical queue 4096 backpressure and per-ant fail-stop isolation (assertions=4101) |
| 056 | Independent | W:MicGateWitnessSuite::gate056 — Off-thread access denied and ledger rejects duplicate/stale commits (assertions=5) |
| 057 | Independent | W:MicGateWitnessSuite::gate057 — Deterministic replay immune to unrelated RNG domain calls (assertions=5) |
| 058 | Independent | CI:v0.0.3-mic-ci.yml (build-unit-reproducibility-and-server & pure-java-fixture) — exact 185 foundation unit tests + 154 MIC fixture checks + 14 boundary probes + 96 witness gates required on candidate commit |
| 059 | Independent | CI:v0.0.3-mic-ci.yml (minecraft-gametest) — 3 baseline foundation GameTests + 1 headless MIC GameTest on Minecraft 26.4.1 required on candidate commit |
| 060 | Independent | W:MicGateWitnessSuite::gate060 — Integrated P-15 full sequence trace (assertions=1) |
| 061 | Independent | CI:v0.0.3-mic-ci.yml (security-and-governance-scan & build-unit-reproducibility-and-server) — static LAW-001/supply-chain/secret/frozen-blob scan and dedicated-server startup smoke probe required on candidate commit |
| 062 | Independent | CI:v0.0.3-mic-ci.yml (build-unit-reproducibility-and-server) — two clean isolated JAR builds verified byte-identical SHA-256 on candidate commit |
| 063 | Independent | CI:Lydite-Test-Vault + Code-Stack + Provenistem + Veraphify + A.R.C.H — fresh five-tool native reconciliation workflows bound to final candidate SHA required after push |
| 064 | Independent | CI:v0.0.3-mic-ci.yml (security-and-governance-scan) — frozen obligation-index.csv (690f2235), MIC-planning-matrix.json (ee393af7), and FoundationUnitTestSuite.java (1808bfba) exact git blob hashes verified; 590/590 obligations remain open |
| 065 | Extension | W:MicGateWitnessSuite::gate065 — Ext: two workers sample same trail at threshold 3000 (assertions=1) |
| 066 | Independent | W:MicGateWitnessSuite::gate066 — Report deposit vs failed/duplicate/headroom (assertions=2) |
| 068 | Independent | W:MicGateWitnessSuite::gate068 — Depleted resource invalidates goal immediately while trail decays (assertions=3) |
| 069 | Independent | W:MicGateWitnessSuite::gate069 — Disjoint simultaneous workers reproducible (assertions=2) |
| 070 | Independent | W:MicGateWitnessSuite::gate070 — Perception radius 4 Manhattan vs 5 and scoped report (assertions=1) |
| 071 | Extension | W:MicGateWitnessSuite::gate071 — Ext: expired, future, and revision-mismatched observations excluded (assertions=1) |
| 072 | Extension | W:MicGateWitnessSuite::gate072 — Ext: shared route invalidated while independent edge intact (assertions=2) |
| 074 | Independent | W:MicGateWitnessSuite::gate074 — Holder death releases lease so second eligible worker claims (assertions=3) |
| 076 | Extension | W:MicGateWitnessSuite::gate076 — Ext: no resource target with remaining demand picks WAIT_SAFE only (assertions=2) |
| 077 | Independent | W:MicGateWitnessSuite::gate077 — Blocked route invalidated and alternative target progresses (assertions=1) |
| 080 | Extension | W:MicGateWitnessSuite::gate080 — Ext: collective effect traceable to individual intent (assertions=1) |
| 083 | Independent | W:MicGateWitnessSuite::gate083 — Commitment window 119 blocked vs 120 permitted (assertions=8) |
| 084 | Independent | W:MicGateWitnessSuite::gate084 — 500bp hysteresis: retain 5499, switch 5500 (assertions=7) |
| 085 | Independent | W:MicGateWitnessSuite::gate085 — 20-tick cooldown blocks return at 139, allows at 140 (assertions=1) |
| 086 | Independent | W:MicGateWitnessSuite::gate086 — 3-strike failure key requires fresh observation/revision/expiry (assertions=4) |
| 087 | Independent | W:MicGateWitnessSuite::gate087 — Exact 20/40/80 backoff sequence 100->120->160->240 (assertions=3) |
| 088 | Independent | W:MicGateWitnessSuite::gate088 — Attempt counter saturates at 3 with single recovery (assertions=1) |
| 089 | Extension | W:MicGateWitnessSuite::gate089 — Ext: mutual claim contention allows feasible alternative and critical drain (assertions=2) |
| 090 | Independent | W:MicGateWitnessSuite::gate090 — No-progress timeout 39 running control vs 40 cancel (assertions=3) |
| 095 | Independent | W:MicGateWitnessSuite::gate095 — All 256 ready ants served within 256 eligible scheduler ticks (assertions=258) |
| 097 | Independent | W:MicGateWitnessSuite::gate097 — Independent seeded trait setup reproduces and differs across seeds (assertions=1) |
| 098 | Extension | W:MicGateWitnessSuite::gate098 — Trait bounds 0/10000 accepted, out-of-range rejected, neutral defined (assertions=4) |
| 100 | Extension | W:MicGateWitnessSuite::gate100 — Authority-driven LARVA->ADULT->incompatible revision gates (assertions=3) |
| 101 | Extension | W:MicGateWitnessSuite::gate101 — Ext: confidence +500/-1000 bounded on valid task outcome only (assertions=3) |
| 104 | Independent | W:MicGateWitnessSuite::gate104 — Two workers with differing expressed exploration traits produce P-04 delta (assertions=1) |
| 105 | Independent | W:MicGateWitnessSuite::gate105 — 1200-tick seeded endurance with caps and conservation (assertions=4803) |
| 106 | Independent | W:MicGateWitnessSuite::gate106 — 12000-tick seeded endurance (assertions=48003) |
| 107 | Independent | W:MicGateWitnessSuite::gate107 — 72000-tick changing route/demand endurance (assertions=1) |
| 108 | Independent | W:MicGateWitnessSuite::gate108 — 576000-tick wait-only logical endurance (bounded) (assertions=1) |
| 109 | Independent | W:MicGateWitnessSuite::gate109 — 1728000-tick wait-only logical endurance (bounded) (assertions=1) |
| 110 | Extension | W:MicGateWitnessSuite::gate110 — Ext: high-water caps and quiescence cleanup zero leaks (assertions=9603) |
| 111 | Extension | W:MicGateWitnessSuite::gate111 — Ext: periodic conservation digest unchanged across endurance (assertions=9603) |
| 112 | Independent | W:MicGateWitnessSuite::gate112 — Repeated 72000-tick periodic & final digests equal (assertions=1) |
| 113 | Extension | W:MicGateWitnessSuite::gate113 — Ext: invalid profile unknown capability / bad range rejected pre-execution (assertions=2) |
| 114 | Independent | W:MicGateWitnessSuite::gate114 — Two synthetic profiles share the exact same selector/engine contract (assertions=2) |
| 116 | Independent | W:MicGateWitnessSuite::gate116 — Profile version switchover rejects stale intent (assertions=2) |
| 117 | Independent | W:MicGateWitnessSuite::gate117 — 4 workers, 4 objectives, 1200 ticks metrics with blocked control (assertions=1) |
| 119 | Independent | W:MicGateWitnessSuite::gate119 — Two fixed configurations compared deterministically (assertions=1) |

Summary: `W=96` (`84` Independent + `12` Extension), `CI=6` (`058`, `059`, `061`, `062`, `063`, `064`), `P=0`, `U=0`. Release clearance: HOLD pending owner review/authorization. Exact-candidate `MR-01`..`MR-04` and `NEW-01`..`NEW-04` fixes verified; `MR-08` (GitHub Actions v4 Node 20 deprecation warnings) remains documented as an open non-code CI note. Five-tool native ecosystem reconciliation runs against the exact final candidate SHA. All 590 legacy obligations remain `open`.
