# AntWork — v0.0.1 Engineering Foundation (`v0.0.1-foundation`)

Bounded, mechanical engineering foundation for **AntWork** on **Minecraft `26.4.1` / Fabric Loader `0.20.1` / Fabric API `0.170.1+26.4.1` / Fabric Loom `1.19.7` / Gradle `9.8.0` / Temurin JDK `25`**.

> **Governing law (`LAW-001`):** Everything is mechanical. No runtime AI/LLM/model calls, no network I/O, no wall-clock randomness, and no unseeded PRNGs in simulation code.

## Scope (`WP-01` – `WP-10`)

| Work Package | Package / Files | Responsibility |
| --- | --- | --- |
| `WP-01` (`AM-022`) | `org.antwork.core.governance` | `LawId`, `ObligationTrace` runtime annotation, `FoundationManifest` |
| `WP-02` (`AM-020`) | `build.gradle`, `gradlew`, `gradle.lockfile`, `org.antwork.fabric` | Locked Fabric `26.4.1` build, reproducible JAR, server lifecycle adapter |
| `WP-03` (`AM-018`) | `src/test/**`, `src/gametest/**`, `.github/workflows/v0.0.1-foundation-ci.yml` | Pure-Java unit tests, Minecraft GameTests, security & `LAW-001` CI scan |
| `WP-04` (`AM-MBA-001`) | `org.antwork.core.decision` | Gated utility `MechanicalDecisionEngine`, bounded basis points, `DecisionTrace` |
| `WP-05` (`FEAT-000002`) | `org.antwork.core.pheromone` | `SparsePheromoneField` with threshold gating (`SC-01`), crowding & saturation feedback (`SC-02`), decay pruning |
| `WP-06` (`AM-010`) | `org.antwork.core.simulation` | `DeterministicRng` (SplitMix64), `TickBudgetScheduler`, `PopulationAccount` (`INDIVIDUAL <-> COHORT` conservation) |
| `WP-07` (`FEAT-000005`, `FEAT-000017`) | `org.antwork.core.identity` | `ColonyId`, `AntId`, `TransactionId`, `IdempotentLedger`, `ExclusiveReservationTable` |
| `WP-08` (`AM-002`) | `org.antwork.core.biology` | `AntBiologicalState`, `LifecycleRules` (claustral founding, temp-dependent development `SC-03`, larval diapause `SC-04`, permanent death) |
| `WP-09` (`AM-003`) | `org.antwork.core.species` | `SpeciesId`, `Caste`, `SpeciesProfile`, freezable `SpeciesRegistry` |
| `WP-10` (`AM-011`) | `org.antwork.core.species.LasiusNigerProfile` | Species 001 (`Lasius niger`): Palearctic native (`SC-10`), no soldier caste (`SC-05`), lab longevity reference (`SC-12`) |

No gameplay blocks, items, entities, crafting recipes, UI screens, or worldgen are included in this foundation branch (`WP-12`–`WP-24` remain deferred).

## Build & Verification Commands

```bash
# Full build, deterministic unit tests, reproducible JAR check, and class verification
./gradlew --no-daemon --console=plain clean build verifyFoundation

# Pure-Java unit test suite only
./gradlew --no-daemon --console=plain unitTest

# Dedicated server startup smoke test
./gradlew --no-daemon --console=plain runServer --args="--nogui"

# Minecraft 26.4.1 GameTests
./gradlew --no-daemon --console=plain runGametest
```

## Retained Phase 0 Evidence & Caveats

- Architecture baseline metadata: `docs/architecture/INDEX.md` (`22` architectures)
- Obligation matrix: `docs/architecture/obligation-reconciliation.md` (`590` obligations)
- Freeze & authorization record: `docs/architecture/MASTER-FREEZE-RECORD.md` (notes original verbatim prose of `AM-MBA-001`, `AM-002`, `AM-003` from private ChatGPT history remains unrecovered)
- Species 001 dossier: `docs/evidence/species-001-lasius-niger.md` (`8/8` categories)