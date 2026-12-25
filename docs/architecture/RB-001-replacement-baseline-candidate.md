# AntWork — replacement architecture baseline RB-001, Revision 0.1

Status: **candidate for explicit owner ratification; not frozen and not the recovered Rev 1.0 texts**.

## Authority, scope and provenance

The source record at phase-0-closure commit `49a3abbeb7cf1c938f9413ea59e78d4300869a99` indexes AM-MBA-001, AM-002 and AM-003 as historically frozen, but contains only their obligation IDs and provisional work-package assignments. The master freeze was conditional on original prose. Both supplied conversation exports were inspected and did not contain the three original revisions. This replacement is **new normative wording**, derived from recorded owner-approved decisions and cross-architecture boundary references, with newly authored acceptance checks. It is not a transcription, retroactive recovery, equivalence assertion, or claim that the original texts have been satisfied.

LAW-001 remains binding: no AI/LLM/ML/neural/generative models or external AI services control ant gameplay. Conventional algorithms, finite state machines, handwritten rules, pathfinding, seeded randomness and bounded mechanics are allowed. Development tooling is not part of gameplay intelligence. No expansion of v0.0.2 scope, no new feature completion, no merge, tag or release follows from this candidate.

Preserve the historical identifiers FS-01–FS-14, BS-01–BS-16 and TS-01–TS-12 (42 total), and the remaining 548 obligations, unchanged and open. The new identifiers below are independently testable replacement requirements. They are grouped by legacy obligation family but **not asserted to match any particular original identifier or original MAC/BAC/SAC clause**. Original-to-new equivalence remains unknown. The 42 new entries do not silently increase or replace the canonical 590-obligation register; adoption requires a separate mapping decision. No original owner-approved contract is implicitly rescinded.

Sources: `docs/architecture/INDEX.md`, `docs/architecture/MASTER-FREEZE-RECORD.md`, `docs/architecture/obligation-reconciliation.md`, `docs/evidence/obligation-index.csv`, `docs/evidence/species-001-lasius-niger.md` at the phase-0 pin above; recorded owner decisions on architectures A–H, Level III, twelve mechanical policies, biological and species boundaries; cross-boundary descriptions in AM-008 and AM-009 planning export (not the missing original texts). Implementation evidence is separate; PR #1 is pinned at `8358867bcbc51e72f168d1bf198bc07d3a43116e`.

## RB-M — mechanical brain (AM-MBA-001 replacement candidate; legacy FS family)

The shared mechanical brain is the sole arbiter of individual actions. Colony demand is input, not a second competing decision authority. Architecture A–H and adaptive Level III remain targets; the following criteria specify gates, not completed implementation.

| New ID | Normative requirement | Minimum acceptance witness |
|---|---|---|
| RB-M01 | Use conventional deterministic mechanics under LAW-001; no model or external inference dependency. | Dependency/source audit and offline gameplay run. |
| RB-M02 | Represent individual behavior with explicit finite states and legal transitions. | Illegal transitions rejected; state transitions tested. |
| RB-M03 | Compose eligible actions with bounded behavior trees; avoid unbounded recursion. | Traversal quota and termination tests. |
| RB-M04 | Use one mechanical utility selector with hard eligibility gates, bounded scores and explicit tie-breaking. | Ineligible action never wins; repeatable selections. |
| RB-M05 | Combine local communication with authoritative colony demand without bypassing eligibility. | Competing demand and local signal scenarios. |
| RB-M06 | Use bounded on-demand mechanical planning; cap planning work and fallback predictably. | Exhaustion, failure and fallback tests. |
| RB-M07 | Represent pheromones sparsely with bounded field and route-network storage, diffusion/decay and numerical safety. | Limit, saturation, decay and chunk-boundary tests. |
| RB-M08 | Bound individual and colony memory; preserve defined adaptation and expiry semantics. | Memory capacity, expiry and reload tests. |
| RB-M09 | Separate inherited behavioral traits from developmental expression and transient state. | Deterministic inheritance and expression tests; no invented species baseline. |
| RB-M10 | Adapt simulation fidelity across individual, cohort, colony and regional tiers without duplicating identities or losing accounted state. | Conservation and repeated round-trip tests across supported tiers. |
| RB-M11 | Use explicit seeded random event streams and stable ordering; scope deterministic guarantees to specified inputs and scheduler. | Identical replay and stream isolation tests. |
| RB-M12 | Represent colony demand via task signals and exclusive reservations; release or reconcile abandoned work. | Contention, cancellation and failure tests. |
| RB-M13 | Apply bounded tick budgets and graceful degradation while distinguishing critical from optional work; fail-stop is not durable rollback. | Workload ceilings, saturation, failure and recovery-contract tests. |
| RB-M14 | Supply bounded developer decision traces and shared engine interfaces parameterized by species profiles. | Trace cap, no gameplay authority in inspector, and cross-profile contract tests. |

## RB-B — biological architecture (AM-002 replacement candidate; legacy BS family)

Biological simulation owns health, development and mortality; individual decisions remain RB-M; colony organization and species-specific capabilities remain separate. Calibration must be evidence-bound and may use explicitly labeled provisional values only within authorized experimental scope.

| New ID | Normative requirement | Minimum acceptance witness |
|---|---|---|
| RB-B01 | Use stable organism identity and explicit lifecycle stage; reject impossible state transitions. | Lifecycle transition table and invalid input tests. |
| RB-B02 | Model egg, larva, pupa and adult development where supported by the species; no fabricated universal timing. | Species-specific stage sequence and timing provenance. |
| RB-B03 | Keep biological age, developmental progress and simulation clock distinct. | Pause, elapsed time and reload tests. |
| RB-B04 | Derive caste eligibility from supported biological and species rules; reject unsupported caste creation. | Allowed/forbidden caste transition tests. |
| RB-B05 | Account for food and nutrient transfers without negative balances, duplication or overflow. | Conservation, boundary and interrupted transfer tests. |
| RB-B06 | Represent hunger and nutrition separately from damage; apply bounded species-appropriate consequences. | Starvation and recovery scenarios with documented units. |
| RB-B07 | Represent temperature exposure and responses using bounded arithmetic and calibrated species parameters. | Temperature threshold/overflow tests and evidence review. |
| RB-B08 | Represent hydration/humidity and environmental exposure as distinct, evidence-labeled inputs where in scope. | Dry/wet scenarios and documented unsupported cases. |
| RB-B09 | Keep injury and healing authoritative in the biological state; avoid double application via combat or vanilla events. | Repeated event and injury/healing integration tests. |
| RB-B10 | Represent irreversible death and defined causes; no duplicate terminal outcome or silent resurrection. | Repeated death event, reload and terminal-state tests. |
| RB-B11 | Apply reproduction only to eligible organisms and conditions, with bounded accounting of offspring. | Eligibility and no-duplication tests. |
| RB-B12 | Track colony maturity separately from individual age and stage. | Colony maturity transitions and cohort tests. |
| RB-B13 | Model lifespan and mortality experimentally until species evidence and rates are calibrated. | Source-linked parameter review and sensitivity tests. |
| RB-B14 | Preserve biological state across fidelity changes, save/load and migration; define failure behavior. | Round-trip, corrupt-data and interrupted-write acceptance tests. |
| RB-B15 | Preserve ownership boundaries: genetics supplies inherited inputs, ecology supplies environmental inputs, biological state resolves injury/death. | Cross-boundary authority and no-double-application tests. |
| RB-B16 | Require documented units, ranges, provenance, uncertainty and validation before declaring species biology calibrated. | Parameter schema tests and dossier-to-parameter audit. |

## RB-T — species and taxonomy (AM-003 replacement candidate; legacy TS family)

One shared engine; species profiles declare permitted variation, not independent competing simulations. Species 001 is Lasius niger in the current project evidence. No species facts are inferred from other ants without explicitly identifying the evidence and uncertainty.

| New ID | Normative requirement | Minimum acceptance witness |
|---|---|---|
| RB-T01 | Use stable namespaced species identity separate from display name and taxonomy labels. | Duplicate ID rejection and rename/save compatibility tests. |
| RB-T02 | Record scientific name, taxonomic identity, evidence references and uncertainty explicitly. | Taxonomy/schema audit. |
| RB-T03 | Make species declaration explicit and registry validation fail closed on missing or invalid required fields. | Duplicate/invalid/unknown profile tests. |
| RB-T04 | Declare caste and reproductive/founding-mode eligibility per species. | Unsupported caste and founding-mode rejection tests. |
| RB-T05 | Declare development and lifecycle parameters with biological applicability and evidence status. | Missing/provisional/calibrated distinction tested. |
| RB-T06 | Describe environmental tolerance and ecological behavior using units and source-bound ranges rather than global defaults. | Missing data and out-of-range validation tests. |
| RB-T07 | Represent geographical and habitat evidence separately from Minecraft biome spawn configuration. | No automatic spawn authorization from real-world range alone. |
| RB-T08 | Declare behavioral and companion/combat eligibility without bypassing RB-M, RB-B or higher-level owner/server policies. | Ineligible action and species policy tests. |
| RB-T09 | Keep profile capabilities separate from individual or lineage genetic modifications; apply approved preset constraints. | Profile/lineage mutation isolation tests. |
| RB-T10 | Support compatible profile evolution with schema versioning and stable identity; reject unsupported downgrade/migration safely. | Versioned save compatibility tests. |
| RB-T11 | Preserve provenance and calibration status for Species 001 evidence, including the eight dossier categories. | Reproducible dossier references and no unsupported certainty. |
| RB-T12 | Add new species through schema, scientific review and mechanical integration tests; no hardcoded exceptional brain authority. | Second-profile contract fixture and quality gate review. |

## Ratification and engineering reconciliation

1. Owner explicitly accepts RB-001 as a newly authored replacement baseline, or supplies the originals for clause-level comparison. Ratify exact file blob/revision, record approval scope, and preserve the conditional historical freeze record. Acceptance is not proof of equivalence to the missing originals.
2. Resolve the 42 legacy ID disposition (retain historical open debt or establish explicitly owner-approved new mappings); preserve the other 548 entries and assess cross-architecture conflicts. Assign WP-05, WP-07 and WP-16 only from documented work-package scope, not by count balancing.
3. Build a separate trace matrix with source, acceptance witness, code, test, status and dependency for each adopted requirement. The v0.0.2 candidate covers a limited foundation only; 180 unit scenarios and three GameTests are not proof of these entire architectures.
4. Verify A.R.C.H. installation and genuine observation separately. Recheck exact PR source and base, CI, scope and approval before any integration. Nothing in this record changes the draft PR or authorizes v0.0.3.

## Review checks

- Historical status, identities and counts preserved; no original clauses claimed recovered.
- All 42 newly authored criteria have independent unique IDs and testable acceptance witnesses: 14 mechanical, 16 biological, 12 species.
- These criteria intentionally distinguish engineering targets from verified candidate behavior and scientific uncertainty.
- Remaining issues: unknown original clause semantics, full 64-requirement mapping, work-package gaps, scientific calibration, durable recovery, A.R.C.H. collision and observation, formal ratification. This is not a release clearance.
