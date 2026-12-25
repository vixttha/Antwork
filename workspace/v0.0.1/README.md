# Antwork

**An ant colony simulation for Minecraft, built on deterministic mechanics.**

Antwork is a standalone Fabric mod in development. The goal is to discover living wild ant colonies, study their behavior and help them thrive — without turning every ant into a pet you command.

> **Development status:** v0.0.2 engineering foundation integrated and verified. Not yet a playable colony mod or public release. This is README draft v0.0.1, pinned to the verified foundation rather than moving development work.

[Explore the foundation](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d) · [Verification results](https://github.com/vixttha/Antwork/actions/runs/51830640480) · [Project issues](https://github.com/vixttha/Antwork/issues)

## The experience we're building

Imagine following a few workers to a small anthill. A queen and her colony live below the surface, gathering food, raising brood and responding to their environment. Observe, provide suitable resources, protect their habitat and gradually gain opportunities to help.

- **Living colonies:** ants make their own decisions through mechanical rules, rather than waiting for player commands.
- **Stewardship:** help a colony by improving its environment and understanding its needs; no instant taming or direct orders to individual ants.
- **A grounded first species:** the black garden ant (*Lasius niger*) is the first selected species profile.

These are the intended gameplay foundations. The actual occupied mound, wild ants, player interaction and trust are not implemented in the verified version below.

## What works today

| System | Verified foundation |
| --- | --- |
| Decision-making | Bounded utility selection and deterministic decision traces |
| Pheromones | Sparse fields, threshold gating, congestion feedback and decay |
| Biology | Founding and lifecycle rules, nutrient accounting and permanent death |
| Colony identity | Colony-scoped ant IDs, exclusive reservations and replay protection |
| Simulation | Seeded randomness, individual/cohort state conservation and tick budgets |
| Minecraft integration | Fabric initialization, dedicated-server startup and foundation GameTests |

**LAW-001: Everything is mechanical.** The simulation uses handwritten rules, deterministic calculations and seeded randomness. No runtime AI models, LLM services or network-based decision-making are part of the simulation.

## Quickstart for developers

There is no playable download yet. The first useful result is a green test run of the integrated foundation.

**Requirements:** Git, JDK 25 (Temurin 25 used in CI), and network access for the first Gradle dependency download. Use the included Gradle wrapper; do not install a separate Gradle version.

Tested baseline: Minecraft 26.4.1 · Fabric Loader 0.20.1 · Fabric API 0.170.1+26.4.1 · Gradle 9.8.0.

From a terminal in a directory where `Antwork-foundation` does not exist:

```bash
git clone --no-checkout https://github.com/vixttha/Antwork.git Antwork-foundation
cd Antwork-foundation
git checkout --detach 0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d
./gradlew --no-daemon --console=plain unitTest
```

On Windows, run the same Git commands, then use `gradlew.bat --no-daemon --console=plain unitTest` (Command Prompt) or `.\gradlew.bat --no-daemon --console=plain unitTest` (PowerShell). The wrapper is present; this baseline's cited public run used Ubuntu.

A successful run prints:

```text
[ANTWORK_V002_UNIT_TESTS_PASSED] total=185
BUILD SUCCESSFUL
```

For the full foundation build and Minecraft GameTests:

```bash
./gradlew --no-daemon --console=plain clean build verifyFoundation
./gradlew --no-daemon --console=plain runGametest
```

The build produces `build/libs/antwork-0.0.2.jar`. It is a development foundation, not a finished or released gameplay mod.

## Verification

The integrated source at [`0185b0a`](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d) passed [public CI](https://github.com/vixttha/Antwork/actions/runs/51830640480):

| Check | Result |
| --- | --- |
| Unit and boundary scenarios | 185 passed |
| Repeated clean build | Matching SHA-256 JAR digests |
| Dedicated server | Runtime initialized and startup completed |
| Minecraft GameTests | Foundation runtime and lifecycle checks passed |
| Static scan | Mechanical-law and governance checks passed |

These checks establish behavior at the pinned source revision. They do not establish live gameplay, biological calibration, all architecture obligations, Windows runtime behavior or release readiness.

## Development direction

1. **Foundation (v0.0.2):** mechanical primitives and verified integrated build.
2. **Next:** represent an actual colony and its habitat in Minecraft.
3. **First playable milestone:** discover an occupied anthill, observe its independent behavior and help through indirect stewardship.

The last two are planned, not delivered. Follow the [architecture index](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/architecture/INDEX.md) and [development evidence](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/evidence/v0.0.2-release-candidate.md) for implementation scope and constraints.

## Project workspaces

These independent BNAI tools preserve development knowledge in separate branches. They are not runtime dependencies of Antwork.

| Workspace | Responsibility |
| --- | --- |
| [Provenistem](https://github.com/vixttha/Antwork/tree/Provenistem) | Ideas, feature decisions and requirements |
| [A.R.C.H.](https://github.com/vixttha/Antwork/tree/A.R.C.H) | Branch history and development continuity |
| [Veraphify](https://github.com/vixttha/Antwork/tree/Veraphify) | Revision-bound implementation evidence |
| [Code Stack](https://github.com/vixttha/Antwork/tree/Code-Stack) | Technology choices and source inventory |
| [Lydite](https://github.com/vixttha/Antwork/tree/Lydite-Test-Vault) | Test catalog and execution evidence |
| [README HQ](https://github.com/vixttha/Antwork/tree/readme-hq) | Documentation and version history (authorized development preview) |

Resolve each branch independently. A workspace link does not mean its records cover the newest product commit or grant write authority.

## Feedback and terms

Report reproducible defects through [GitHub Issues](https://github.com/vixttha/Antwork/issues), including the exact source commit, environment and steps. Distinguish defects in the existing foundation from proposed gameplay.

No Antwork license or public release is present at this baseline. Third-party tools and Minecraft/Fabric components retain their own terms.
