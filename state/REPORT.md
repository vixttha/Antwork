# Code Stack · Antwork

Source commit `8358867bcbc51e72f168d1bf198bc07d3a43116e` · package v0.0.3.4 · inherited engine v0.0.3

## Observed stack

**Languages**

- Shell · 1 tracked files
- Batch · 1 tracked files
- Java · 36 tracked files

**Formats**

- YAML · 2 tracked files
- Git configuration · 1 tracked files
- Markdown · 14 tracked files
- JSON · 2 tracked files

- **.** · Batch, Java, Shell · build tool Gradle
- CI definitions observed · 2
- Files requiring classification review · 7

## Language recommendations

| Component and role | Language | Verdict | Why | Benefit | Cost or validation needed |
| --- | --- | --- | --- | --- | --- |
| . · JVM component | [Java](https://docs.oracle.com/javase/specs/) | **keep** | Present in this component and a fit for the detected or stated role. An alternative should solve a specific constraint. | Fits an existing JVM build and library ecosystem. | A new JVM distribution and process boundary carry deployment and integration costs. Evidence · [build.gradle](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/build.gradle), [src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java) |
| . · JVM component | [Kotlin](https://kotlinlang.org/docs/java-interop.html) | **defer** | Consider if a stated requirement gives this runtime a concrete advantage over the baseline. | JVM interoperability can preserve an existing Java ecosystem. | Adding a second JVM language still changes compilation and maintenance. Evidence · [build.gradle](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/build.gradle), [src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java) |
| . · Unclassified source | Batch | **keep** | Detected source needs an owner for comparison. Assess its role before a migration. | Retains the current implementation. | No reviewed tradeoff profile exists in this template. Evidence · [gradlew.bat](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/gradlew.bat) |
| . · Unclassified source | Shell | **keep** | Detected source needs an owner for comparison. Assess its role before a migration. | Retains the current implementation. | No reviewed tradeoff profile exists in this template. Evidence · [gradlew](https://github.com/vixttha/Antwork/blob/8358867bcbc51e72f168d1bf198bc07d3a43116e/gradlew) |

Profiles screened out by component role · C#, C++, Cython, Go, JavaScript, PHP, Python, Ruby, Rust, Swift, TypeScript

## Refresh and owner decisions

Comparison · same-commit
Changed tracked paths · 0
Recommendations to revisit · 0

- . · Java · keep · current · Owner approved existing Java Minecraft/Fabric gameplay and mechanical simulation implementation; no language migration.
- . · Kotlin · defer · current · Owner approved deferring Kotlin; no unmet requirement warrants another JVM language.
- . · Batch · keep · current · Owner approved retaining existing Batch automation for Windows, not gameplay.
- . · Shell · keep · current · Owner approved retaining existing Shell automation for Linux and public runners, not gameplay.

## Technology discovery

Static findings; installed and runtime versions are unknown.

| Technology | Category | Component | Scope | Evidence |
| --- | --- | --- | --- | --- |
| build:gradle | build&#95;system | . | not applicable | observed · build.gradle · path-marker |
| format:git-configuration | data&#95;format | . | not applicable | observed · .gitignore · inherited-formats |
| format:json | data&#95;format | . | not applicable | observed · src/gametest/resources/fabric.mod.json · inherited-formats; observed · src/main/resources/fabric.mod.json · inherited-formats |
| format:markdown | data&#95;format | . | not applicable | observed · README.md · inherited-formats; observed · docs/architecture/INDEX.md · inherited-formats; observed · docs/architecture/MASTER-FREEZE-RECORD.md · inherited-formats; observed · docs/architecture/obligation-reconciliation.md · inherited-formats; observed · docs/evidence/final-triple-audit.md · inherited-formats; observed · docs/evidence/gametest-verification-51763121838.md · inherited-formats; observed · docs/evidence/infrastructure-verification-51761755389.md · inherited-formats; observed · docs/evidence/phase-0-closure.md · inherited-formats; observed · docs/evidence/species-001-lasius-niger.md · inherited-formats; observed · docs/evidence/toolchain-verification-51759519497.md · inherited-formats; observed · docs/evidence/v0.0.1-foundation-verification.md · inherited-formats; observed · docs/evidence/v0.0.2-initial-audit.md · inherited-formats; observed · docs/evidence/v0.0.2-release-candidate.md · inherited-formats; observed · docs/evidence/v0.0.2-workload-checkpoint.md · inherited-formats |
| format:yaml | data&#95;format | . | not applicable | observed · .github/workflows/v0.0.1-foundation-ci.yml · inherited-formats; observed · .github/workflows/v0.0.2-hardening-ci.yml · inherited-formats |
| language:batch | programming&#95;language | . | not applicable | observed · gradlew.bat · inherited-languages |
| language:java | programming&#95;language | . | not applicable | observed · src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java · inherited-languages; observed · src/main/java/org/antwork/core/biology/AntBiologicalState.java · inherited-languages; observed · src/main/java/org/antwork/core/biology/ColonyMaturityStage.java · inherited-languages; observed · src/main/java/org/antwork/core/biology/DeathCause.java · inherited-languages; observed · src/main/java/org/antwork/core/biology/LifeStage.java · inherited-languages; observed · src/main/java/org/antwork/core/biology/LifecycleRules.java · inherited-languages; observed · src/main/java/org/antwork/core/decision/BasisPoints.java · inherited-languages; observed · src/main/java/org/antwork/core/decision/DecisionCandidate.java · inherited-languages; observed · src/main/java/org/antwork/core/decision/DecisionTrace.java · inherited-languages; observed · src/main/java/org/antwork/core/decision/MechanicalDecisionEngine.java · inherited-languages; observed · src/main/java/org/antwork/core/governance/FoundationManifest.java · inherited-languages; observed · src/main/java/org/antwork/core/governance/LawId.java · inherited-languages; observed · src/main/java/org/antwork/core/governance/ObligationTrace.java · inherited-languages; observed · src/main/java/org/antwork/core/identity/AntId.java · inherited-languages; observed · src/main/java/org/antwork/core/identity/ColonyId.java · inherited-languages; observed · src/main/java/org/antwork/core/identity/ExclusiveReservationTable.java · inherited-languages; observed · src/main/java/org/antwork/core/identity/IdempotentLedger.java · inherited-languages; observed · src/main/java/org/antwork/core/identity/TransactionId.java · inherited-languages; observed · src/main/java/org/antwork/core/pheromone/CellPos.java · inherited-languages; observed · src/main/java/org/antwork/core/pheromone/PheromoneChannel.java · inherited-languages; observed · src/main/java/org/antwork/core/pheromone/SparsePheromoneField.java · inherited-languages; observed · src/main/java/org/antwork/core/simulation/DeterministicRng.java · inherited-languages; observed · src/main/java/org/antwork/core/simulation/FidelityTier.java · inherited-languages; observed · src/main/java/org/antwork/core/simulation/PopulationAccount.java · inherited-languages; observed · src/main/java/org/antwork/core/simulation/TickBudgetScheduler.java · inherited-languages; observed · src/main/java/org/antwork/core/species/BiogeographicRegion.java · inherited-languages; observed · src/main/java/org/antwork/core/species/CalibrationStatus.java · inherited-languages; observed · src/main/java/org/antwork/core/species/Caste.java · inherited-languages; observed · src/main/java/org/antwork/core/species/FoundingMode.java · inherited-languages; observed · src/main/java/org/antwork/core/species/LasiusNigerProfile.java · inherited-languages; observed · src/main/java/org/antwork/core/species/SpeciesId.java · inherited-languages; observed · src/main/java/org/antwork/core/species/SpeciesProfile.java · inherited-languages; observed · src/main/java/org/antwork/core/species/SpeciesRegistry.java · inherited-languages; observed · src/main/java/org/antwork/fabric/AntworkMod.java · inherited-languages; observed · src/main/java/org/antwork/fabric/AntworkServerRuntime.java · inherited-languages; observed · src/test/java/org/antwork/foundation/FoundationUnitTestSuite.java · inherited-languages |
| language:shell | programming&#95;language | . | not applicable | observed · gradlew · inherited-languages |
| tool:github-actions | development&#95;tooling | . | not applicable | observed · .github/workflows/v0.0.1-foundation-ci.yml · path-marker; observed · .github/workflows/v0.0.2-hardening-ci.yml · path-marker |

### Coverage

- programming&#95;language · partial · inventory
- framework · partial · python, javascript, rust, go
- runtime · partial · python, javascript, rust, go
- library · partial · python, javascript, rust, go
- database · reserved · no detector
- application&#95;engine · partial · godot, unity, blender
- data&#95;format · partial · inventory
- build&#95;system · partial · manifest, python, javascript, rust, go, tooling
- communication&#95;protocol · reserved · no detector
- development&#95;tooling · partial · python, javascript, rust, go, ci, tooling
- deployment&#95;technology · partial · tooling

### Diagnostics

- unsupported-manifest-form · build.gradle · manifest

### Discovery limitations

- Static pinned source signals only; runtime and installed versions unknown.
- Direct supported declarations only; no transitive or lockfile resolution.
- Unmatched packages have unknown classification; reserved categories have no detectors.
- Inherited ownership and component conventions are bounded; presence is not proof of use.
- Names and version constraints use bounded grammar; do not place secrets in names or paths.
- Limits: 256 KiB per manifest, 32 levels, 16384 nodes, 2048 manifests, 16384 observations, 2048 diagnostics.

## Component intelligence

Static architecture only; runtime connections unresolved.

Coverage: partial

### Component .

- Status: observed; root fallback: False
- Inherited component: True
- Runtime verified: False
- Boundary: manifest-backed · observed · build.gradle · inherited-manifest · blob 53bfb18c0eed44ebadf8257f82a2a53123e00123 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Boundary: source-backed · observed · gradlew · inherited-language-sample · blob 249efbb032ce46a80c687c0723eb172e85f6a136 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Boundary: source-backed · observed · gradlew.bat · inherited-language-sample · blob 03754c4c3d9206f5c9ef69e41990dfe26a05251e · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Boundary: source-backed · observed · src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java · inherited-language-sample · blob 217f0393b2ac25ae442f3899801e6f521160bbf9 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Role: jvm · ecosystem · inferred · observed · build.gradle · inherited-role-signal · blob 53bfb18c0eed44ebadf8257f82a2a53123e00123 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Role: unknown · unresolved · unresolved · observed · gradlew · inherited-role-signal · blob 249efbb032ce46a80c687c0723eb172e85f6a136 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Role: unknown · unresolved · unresolved · observed · gradlew.bat · inherited-role-signal · blob 03754c4c3d9206f5c9ef69e41990dfe26a05251e · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: build:gradle · scope not specified · category build&#95;system · build-signal · runtime verified False
  - Evidence: observed · build.gradle · path-marker · blob 53bfb18c0eed44ebadf8257f82a2a53123e00123 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: format:git-configuration · scope not specified · category data&#95;format · data-format · runtime verified False
  - Evidence: observed · .gitignore · inherited-formats · blob 2516739901cb99a61a17a7c075d86cb983a71f1d · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: format:json · scope not specified · category data&#95;format · data-format · runtime verified False
  - Evidence: observed · src/gametest/resources/fabric.mod.json · inherited-formats · blob f91bfd3c0c4b38c10cea664ae37d80df81fc66ff · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/resources/fabric.mod.json · inherited-formats · blob 99cf47df4ce5cf00029d2b3a9757220b89b33dc5 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: format:markdown · scope not specified · category data&#95;format · data-format · runtime verified False
  - Evidence: observed · README.md · inherited-formats · blob dd3ed4c89268024c9dd4bc93a4967d06cfddda94 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/architecture/INDEX.md · inherited-formats · blob dfba8a008ea92f9b48c1304e337be896418d1c06 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/architecture/MASTER-FREEZE-RECORD.md · inherited-formats · blob c38c2127a1fe56ee7009e4cb2d941b0bd49991d9 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/architecture/obligation-reconciliation.md · inherited-formats · blob 2a22de0a2b035f42a3d8806f8f62b6e42a096cc1 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/final-triple-audit.md · inherited-formats · blob dee40b18102a267b01e0f11f9b47497339a1f87d · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/gametest-verification-51763121838.md · inherited-formats · blob c98b5b6a2ca882bc318adac7603e6e0948cca9ac · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/infrastructure-verification-51761755389.md · inherited-formats · blob 589051fea7c944b521033be2fd5f7aaf93158368 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/phase-0-closure.md · inherited-formats · blob 03cdd7cdc974a080dd5cb7a7336fbd7f48b53447 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/species-001-lasius-niger.md · inherited-formats · blob eae599556d0468345aac97c24eec9a59de508ee5 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/toolchain-verification-51759519497.md · inherited-formats · blob 4df8b1b2126f3a4299e6d5b3da940d70cf9f0071 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/v0.0.1-foundation-verification.md · inherited-formats · blob fbd77e1b185c15b3527b31dc58705c66eda03206 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/v0.0.2-initial-audit.md · inherited-formats · blob 2c07542fd0cd69991b625b268a804019b1a8f44a · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/v0.0.2-release-candidate.md · inherited-formats · blob 4f69273d9264a79d812205a80cf7d1d5a2b7f348 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · docs/evidence/v0.0.2-workload-checkpoint.md · inherited-formats · blob ad8e3f64a84a54122208065080cd0b814f747144 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: format:yaml · scope not specified · category data&#95;format · data-format · runtime verified False
  - Evidence: observed · .github/workflows/v0.0.1-foundation-ci.yml · inherited-formats · blob 2111b3590ac5f59349ca08aaf7a9dc2d7351cb9f · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · .github/workflows/v0.0.2-hardening-ci.yml · inherited-formats · blob a521a3d18966710aa3c5cfa40ca5967faa64cf05 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: language:batch · scope not specified · category programming&#95;language · source-language · runtime verified False
  - Evidence: observed · gradlew.bat · inherited-languages · blob 03754c4c3d9206f5c9ef69e41990dfe26a05251e · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: language:java · scope not specified · category programming&#95;language · source-language · runtime verified False
  - Evidence: observed · src/gametest/java/org/antwork/gametest/AntworkFoundationGameTest.java · inherited-languages · blob 217f0393b2ac25ae442f3899801e6f521160bbf9 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/biology/AntBiologicalState.java · inherited-languages · blob fae3726aaa45750e6b5f4c558d9bfb00978ce871 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/biology/ColonyMaturityStage.java · inherited-languages · blob 8290bc36838aa944a7a3ef1fa2e2e90c86759ec9 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/biology/DeathCause.java · inherited-languages · blob 55b95d853e1a58574e3f780d74d6b8b6dce20344 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/biology/LifeStage.java · inherited-languages · blob 136b936065254f3b7754c5bda7ee4cecdde29be9 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/biology/LifecycleRules.java · inherited-languages · blob 50448274254576d174a187949820a84ba83d06a2 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/decision/BasisPoints.java · inherited-languages · blob 67ea77093a0777a4c427877d75613f4c5a816f64 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/decision/DecisionCandidate.java · inherited-languages · blob 7303d78744edf94fc7b549093f6c07a4088a7053 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/decision/DecisionTrace.java · inherited-languages · blob c74a9eca3a41ab229a38038f3ebd1a36164d9c71 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/decision/MechanicalDecisionEngine.java · inherited-languages · blob 8ae7d77f2ac40fb63eaef1d27a6cbd1da07891c5 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/governance/FoundationManifest.java · inherited-languages · blob da5091b92a1e5d473c39d0506e0468f154f3c7fa · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/governance/LawId.java · inherited-languages · blob 2892f63d668d9c496546beb497eac5bab583c32b · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/governance/ObligationTrace.java · inherited-languages · blob a1d28df1f28de10838a080ffc5e967624fa256e0 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/identity/AntId.java · inherited-languages · blob b7946ebfc5f762415191f0878a2ffb251fc8bcb5 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/identity/ColonyId.java · inherited-languages · blob 42afa58652f585fd65e2e66b252c80239580995c · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/identity/ExclusiveReservationTable.java · inherited-languages · blob 1255dd1c263ee40eb41672e8cc997d9afaf3c83b · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/identity/IdempotentLedger.java · inherited-languages · blob eeed7c841adfb7f5b01ffb6a4617d52e3dfa7fb1 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/identity/TransactionId.java · inherited-languages · blob 21eb90e12f146c7659bc698069af7b5625098975 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/pheromone/CellPos.java · inherited-languages · blob 8b58c4b45deb69fcba749adea438f3b6414e34fa · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/pheromone/PheromoneChannel.java · inherited-languages · blob a1f84f125edf92830ff3f063c1d423218e5e717b · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/pheromone/SparsePheromoneField.java · inherited-languages · blob 44a432cb3c4e0727c192914f48a77b64cd562903 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/simulation/DeterministicRng.java · inherited-languages · blob f2da0e43bd1ab5093a230a447d03b663a54b53ca · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/simulation/FidelityTier.java · inherited-languages · blob 45e15702f3effa85eeeb3233645ab903bbdd2afc · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/simulation/PopulationAccount.java · inherited-languages · blob 4df3fa30ff736c0bbfe0ab5c8c0f3a583b412d0c · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/simulation/TickBudgetScheduler.java · inherited-languages · blob e557c11292f9c1c7fb27a1ef53f28b116b87e8d1 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/BiogeographicRegion.java · inherited-languages · blob e61a18f8d59a79d8e3b746092c853074c75258ee · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/CalibrationStatus.java · inherited-languages · blob d786ad29deaae14a69be8bbb03f386bb7ed9bf3c · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/Caste.java · inherited-languages · blob 157f036da09f95c4750fe8c440a39ff038277381 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/FoundingMode.java · inherited-languages · blob 7b011145307f0e769e5e63bb9d15c0ce7ffd8eb0 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/LasiusNigerProfile.java · inherited-languages · blob 7739a3193e9718b23f2e5008c1236b8259337313 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/SpeciesId.java · inherited-languages · blob 191a088c733afc56015af68c80fc6fae6f3bb80d · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/SpeciesProfile.java · inherited-languages · blob 9ed966695741fa3f8d8eb305807840fbb5a91b27 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/core/species/SpeciesRegistry.java · inherited-languages · blob c474fdf594cdb44e7ce7fecacac0551af425187b · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/fabric/AntworkMod.java · inherited-languages · blob 9cd1d6f38e348d67f639ceadf4f58ed9d5d93ab4 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/main/java/org/antwork/fabric/AntworkServerRuntime.java · inherited-languages · blob 03e8afb2a9c5156a670e687f9b575a221d0dc269 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · src/test/java/org/antwork/foundation/FoundationUnitTestSuite.java · inherited-languages · blob abe69cb9c8279a1ac6e928401901ccde060d99dd · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: language:shell · scope not specified · category programming&#95;language · source-language · runtime verified False
  - Evidence: observed · gradlew · inherited-languages · blob 249efbb032ce46a80c687c0723eb172e85f6a136 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
- Technology: tool:github-actions · scope not specified · category development&#95;tooling · development-signal · runtime verified False
  - Evidence: observed · .github/workflows/v0.0.1-foundation-ci.yml · path-marker · blob 2111b3590ac5f59349ca08aaf7a9dc2d7351cb9f · source 8358867bcbc51e72f168d1bf198bc07d3a43116e
  - Evidence: observed · .github/workflows/v0.0.2-hardening-ci.yml · path-marker · blob a521a3d18966710aa3c5cfa40ca5967faa64cf05 · source 8358867bcbc51e72f168d1bf198bc07d3a43116e

### Static relationships

- technology-association: . · build:gradle · scope not specified
- technology-association: . · format:git-configuration · scope not specified
- technology-association: . · format:json · scope not specified
- technology-association: . · format:markdown · scope not specified
- technology-association: . · format:yaml · scope not specified
- technology-association: . · language:batch · scope not specified
- technology-association: . · language:java · scope not specified
- technology-association: . · language:shell · scope not specified
- technology-association: . · tool:github-actions · scope not specified

### Shared technologies

- None within retained scope.

### Architecture diagnostics

- discovery-unsupported-manifest-form · build.gradle · not specified
- unresolved-functional-responsibility · . · not specified
- unresolved-role · . · unknown

### Architecture coverage and limitations

- Limited: False
- Association units: 101
- programming&#95;language · partial · inventory
- framework · partial · python, javascript, rust, go
- runtime · partial · python, javascript, rust, go
- library · partial · python, javascript, rust, go
- database · reserved · no detector
- application&#95;engine · partial · godot, unity, blender
- data&#95;format · partial · inventory
- build&#95;system · partial · manifest, python, javascript, rust, go, tooling
- communication&#95;protocol · reserved · no detector
- development&#95;tooling · partial · python, javascript, rust, go, ci, tooling
- deployment&#95;technology · partial · tooling
- Static source and declared goals only; no runtime dependency, communication, compatibility or actual use verified.
- Inherited component ownership is a path convention, not a verified architectural boundary; goal roots may influence ownership.
- Shared identities and containment are static associations, not dependency edges.
- Unknown or unsupported responsibilities remain unresolved; partial coverage is not evidence of absence.
- New output omits unsafe paths and arbitrary goal text; inspect the inherited goal record for its requirement.
- Limits: 2048 profiles, 16384 architecture association units (including evidence and index memberships), 2048 diagnostics.

## Evidence limits

This report uses tracked source, manifest signals and a bundled comparison catalog. A CI definition shows intended coverage. Runtime, performance and platform claims require separate validation.
The linked primary documentation is catalog evidence. This run did not fetch the links or execute target code.
