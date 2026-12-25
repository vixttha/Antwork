# Antwork

**A living world beneath your feet.**

Antwork is a standalone Minecraft Fabric mod in development that aims to make ant colonies behave like independent living systems. Discover wild colonies, learn from their behavior and help them thrive through stewardship, not direct orders.

> **Status:** v0.0.2 mechanical foundation integrated and verified. No playable colony gameplay or public release yet. README v0.0.1 is installed on the v0.0.3 development branch, based on [the verified source](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d).

[What works today](#what-works-today) · [Quickstart](#quickstart-for-developers) · [Verification](#verification) · [Development direction](#development-direction) · [BNAI workspaces](#project-workspaces)

## The experience we're building

Follow a worker back to a little anthill. Below it, a queen, workers and brood live independently. Observe their needs, improve their habitat and earn gameplay trust gradually. The colony remains autonomous: food does not instantly tame ants, and individual ants are not directly commanded.

The first selected species is the **black garden ant (*Lasius niger*)**. Occupied mounds, visible ant entities, player interaction and the stewardship loop are planned rather than implemented in the verified foundation.

## What works today

| System | Verified foundation |
| --- | --- |
| Mechanical decisions | Gated utility selection, deterministic scoring and traceable outcomes |
| Pheromones | Sparse fields, threshold gating, crowding feedback and decay |
| Biology | Founding and lifecycle rules, nutrient conservation and permanent death |
| Identity and population | Colony-scoped IDs, reservations, replay protection and individual/cohort conservation |
| Simulation | Seeded randomness and bounded tick scheduling |
| Minecraft integration | Fabric lifecycle adapter, dedicated-server startup and foundation GameTests |

The current design is mechanical, not model-driven. The server runtime owns the registry, identity ledger, scheduler and pheromone field; its tick entry calls the scheduler. Other tested decision, population and biology primitives are not yet a complete gameplay loop.

```text
Minecraft / Fabric
       |
       v
Antwork server runtime
       |-- Species registry
       |-- Transaction ledger
       |-- Tick scheduler
       '-- Sparse pheromone field
```

**LAW-001: Everything is mechanical.** Conventional handwritten algorithms, explicitly seeded randomness and bounded state power the simulation. No runtime AI models, LLM calls or external AI services. [Mechanical core and scope](docs/readme/v0.0.1/MECHANICAL-CORE.md)

## Quickstart for developers

There is no playable download yet. The first useful result is a verified test run of the integrated foundation.

Requirements: Git, JDK 25 (Temurin 25 used in CI), network access for the first dependency download, and a terminal. From a directory where `Antwork-foundation` does not exist:

```bash
git clone --no-checkout https://github.com/vixttha/Antwork.git Antwork-foundation
cd Antwork-foundation
git checkout --detach 0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d
./gradlew --no-daemon --console=plain unitTest
```

Expected result:

```text
[ANTWORK_V002_UNIT_TESTS_PASSED] total=185
BUILD SUCCESSFUL
```

Use the included Gradle wrapper. On Windows, after the same Git commands, use `.\gradlew.bat --no-daemon --console=plain unitTest` in PowerShell or `gradlew.bat --no-daemon --console=plain unitTest` in Command Prompt. Windows commands are provided, not independently replayed in the cited Ubuntu run.

[Full build, GameTests and troubleshooting](docs/readme/v0.0.1/DEVELOPMENT.md) · [Verified quickstart replay](https://github.com/vixttha/Antwork/actions/runs/51831494247)

## Verification

The [integrated v0.0.2 baseline](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d) passed [all three public CI jobs](https://github.com/vixttha/Antwork/actions/runs/51830640480):

| Check | Result |
| --- | --- |
| Unit and boundary scenarios | 185 passed |
| Two clean builds | Matching JAR SHA-256 |
| Dedicated server | Startup and runtime readiness passed |
| Minecraft GameTests | Foundation lifecycle and runtime checks passed |
| Static scan | Mechanical-law and governance checks passed |

This is evidence of a tested engineering foundation, not proof of playable ants, release readiness, biological calibration or full architecture completion. [Evidence, artifact checks and validation limits](docs/readme/v0.0.1/EVIDENCE.md)

## Development direction

1. **v0.0.2:** verified mechanical foundation, integrated into the foundation branch.
2. **v0.0.3:** development branch initialized from v0.0.2; Mechanical Intelligence Core planning tracked in [issue #3](https://github.com/vixttha/Antwork/issues/3). No implementation or test pass is claimed here.
3. **First playable milestone:** discovery of a living anthill, observation and indirect stewardship. Gameplay remains future work.

[Architecture index](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/architecture/INDEX.md) · [Documentation and product version history](docs/readme/v0.0.1/CHANGELOG.md)

## Project workspaces

Antwork uses Branch-Native Agent Infrastructure (BNAI). Each installed tool has an independent branch and job. They preserve engineering knowledge; they are not Minecraft runtime dependencies.

| Tool | Responsibility |
| --- | --- |
| [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) | Ideas, features, requirements and decision history |
| [A.R.C.H.](https://github.com/vixttha/Antwork/tree/A.R.C.H) | Branch continuity and lifecycle records |
| [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) | Evidence pinned to exact source revisions |
| [Code Stack](https://github.com/vixttha/Antwork/tree/Code-Stack) | Technology choices and technical inventory |
| [Lydite](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) | Test catalog and execution evidence |
| [README HQ](https://github.com/vixttha/Antwork/tree/readme-hq) | Documentation authoring and version history (authorized development preview) |

[Workspace entry points, current evidence and handoff rules](docs/readme/v0.0.1/WORKSPACES.md). Installation is not proof that a tool's records cover every new product revision.

## Feedback and terms

Report reproducible foundation defects or gameplay proposals through [GitHub Issues](https://github.com/vixttha/Antwork/issues). Include the full source commit, environment, reproduction steps and observed versus expected result.

No Antwork license or public release is present at the pinned baseline. Third-party tools and Minecraft/Fabric components retain their own terms.
