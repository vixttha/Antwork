# RB-001 ratification record

Owner authorization: current chat request explicitly directs ratification of RB-001 as replacement baseline (2026-12-25). Recorded by assistant; not a cryptographic owner signature.

Adopted normative text: Revision 0.1, blob `2ef497fe196547d2ef0d980da7e18a61cfc48a5c`, commit `368ff09911877f20f7fac0251dee584b007299e4`. This record supersedes its candidate status only. LAW-001 remains binding. Original historical texts remain unavailable; no equivalence asserted. All 590 legacy obligations remain open, including 42 historical source obligations. New requirements are tracked separately. No implementation completion or release clearance is implied.

## Adopted acceptance register

All 42 requirements remain open pending complete code/test evidence. This is a requirements inventory, not completed engineering traceability.

| ID | Requirement | Acceptance witness |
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
