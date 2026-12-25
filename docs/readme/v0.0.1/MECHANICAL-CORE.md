# Mechanical core and boundaries

[Back to README](../../../README.md) · [Developer instructions](DEVELOPMENT.md) · [Evidence](EVIDENCE.md)

This guide describes the integrated v0.0.2 source at [0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d](https://github.com/vixttha/Antwork/tree/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d), not an implementation promise for v0.0.3. LAW-001 requires ordinary mechanical algorithms, bounded deterministic state and no runtime AI models or network-based decision-making.

## Actual runtime structure

```text
AntworkMod (Fabric lifecycle)
    -> AntworkServerRuntime (per-server state)
         owns SpeciesRegistry, IdempotentLedger,
              TickBudgetScheduler, SparsePheromoneField
         onServerTick -> scheduler.runTick
```

This text diagram is selectable, does not rely on colors or icons and is the actual ownership/call relationship observed in [AntworkServerRuntime](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/fabric/AntworkServerRuntime.java). It is not a dependency diagram of every subsystem. The other primitives below are tested separately; their existence does not imply they are all wired into gameplay.

| Source route | Responsibility | Boundary |
| --- | --- | --- |
| [MechanicalDecisionEngine](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/decision/MechanicalDecisionEngine.java) | Eligibility gates, utility, seeded jitter and priority tie-break; trace output | Maximum 256 candidates and 1,000 basis points jitter; no learned or external model |
| [SparsePheromoneField](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/pheromone/SparsePheromoneField.java) | Bounded sparse signal, feedback and decay | Foundation field, not an observed worker trail in a playable world |
| [TickBudgetScheduler](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/simulation/TickBudgetScheduler.java) | Bounded critical/optional work | 4,096 maximum entries per queue; critical callback failure retains the task and fail-stops; no automatic retry of partial effects |
| [PopulationAccount](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/simulation/PopulationAccount.java) | Preserve individual/cohort state and resource accounting | Full dormant records retained; compressed regional simulation not established |
| [AntBiologicalState](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/biology/AntBiologicalState.java) | Reject mismatched colony identity at construction | Verified identity invariants, not rendered ant entities |
| [LifecycleRules](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/biology/LifecycleRules.java) | Founding, development and death rules | Biological coefficients provisional; no real-world calibration claim |
| [LasiusNigerProfile](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/java/org/antwork/core/species/LasiusNigerProfile.java) | Initial black garden ant profile | No soldier caste in this profile; no species content pack claimed |

## Intended gameplay, not implemented

The player discovers a small, living colony, observes it and helps through environmental stewardship. The queen, workers and brood retain independent mechanical behavior. Trust is a gameplay abstraction, not biological domestication. Player-visible needs presentation remains open. The [v0.0.3 MIC planning issue](https://github.com/vixttha/Antwork/issues/3) contains P-01–P-16 and proposed acceptance gates; owner acceptance and implementation remain separate. The historical 590 obligations are preserved and not marked closed by this guide. See [architecture index](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/docs/architecture/INDEX.md).
