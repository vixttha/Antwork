# Phase 0 closure evidence — 2026-12-25
Status: HOLD. No implementation or master freeze authorized.
## Repository baseline
- main: 0a92c26b647db83bc7d9739eca50c62f67354451 (README only)
- Provenistem: 568e588d0bbef3cd5b50995a317e15bbc3992755 (20 feature and 12 idea record files, indexes and schemas present)
- A.R.C.H: 9e66bba87b17c284b44f2db30aa2d86e43bf8ac9 (61 files; no matching AntWork architecture filenames found)
## Source recovery
Prior project/library search recovered planning exports but not complete original frozen AM-MBA-001, AM-002, AM-003 texts. Preserve existing freeze and 42 obligations; 548 proposed obligations remain open. No claim of exhaustive clause reconciliation.
## Platform evidence
Fabric official development page https://fabricmc.net/develop/ lists Minecraft 26.4.1, Loader 0.20.1, API 0.170.1+26.4.1 and Loom 1.20-SNAPSHOT. Official 26.4 announcement https://www.fabricmc.net/2026/12/08/264.html recommends Loom 1.19 and Gradle 9.8.0 for 26.4. Exact stable Loom patch, Java and full 26.4.1 build compatibility remain unverified; do not pin a snapshot as release baseline.
## Species evidence
Matte & Billen (2021), DOI 10.20362/am.013003: founding queen flight-muscle breakdown supports stored nutrient accounting.
Madsen & Offenberg (2017), Asian Myrmecology 9 e009003: typical single claustral queen founding, occasional queen associations; do not model universal multi-queen colonies.
Psalti et al. (2021), DOI 10.1186/s12862-021-01890-x: founding queens reared without food in experimental conditions; do not require external foraging before first workers.
Konu et al. (2022), DOI 10.1111/imb.12809: laboratory carbohydrate/protein feeding and moisture management; not universal wild thresholds.
Species remains provisional; complete taxonomy, ecology, caste and numerical evidence pending.
## Outstanding
Original frozen texts, complete obligation mapping, catalog reconciliation and native validation, exact stable toolchain verification, complete species dossier, owner freeze and implementation authorization.
No paid compute, no gameplay code, no merges. This evidence record is not a substitute for original architecture documents.

## Verified Updates — 2026-12-25
- **Toolchain compile compatibility**: **PASS** — GitHub Actions run `51759519497` (`bf44d67fad3f8ecec36a21f5c7b5cf89b107bba2`) compiled and verified `antwork-phase0-probe-0.0.0-probe.jar` containing `org/antwork/verification/Probe.class` and `fabric.mod.json` with `Minecraft 26.4.1`, `Fabric Loader 0.20.1`, `Fabric API 0.170.1+26.4.1`, `Fabric Loom 1.19.7` (stable), `Gradle 9.8.0`, and `Temurin JDK 25.0.5.1+2-LTS`. Artifact `17838432488` retained until `2027-01-01T09:08:16Z`. See `docs/evidence/toolchain-verification-51759519497.md`.
- **Code-Stack**: Installed `v0.0.3.4` (`vixttha/Code-Stack@60546fa78456211b94df660683b11e0e529e7b24`) on dedicated branch `Code-Stack` (`57b9603fd16f2ab11b65c1e4aeb78fe861cb575b`). Initial read-only review passed (`receipt.json`: `result: pass`, `9` evidence paths bound, `11` tracked entries).
- **Provenistem**: Regenerated derived indexes with native `library.py build` and passed `library.py check` (`12` ideas, `20` features) on branch `Provenistem` (`f4a20a1f18ff5206b5dd5f4586b0cf4c4e8298eb`).
- **A.R.C.H**: Distribution `v0.0.1.8` verified at `9e66bba87b17c284b44f2db30aa2d86e43bf8ac9`; consumer bootstrap remains pending owner attestation.
- **Status**: Still **HOLD** for master architecture freeze and gameplay implementation pending original frozen architecture documents, clause-level obligation mapping, A.R.C.H bootstrap, wrapper/lockfile/GameTest infrastructure, and explicit owner authorization.
