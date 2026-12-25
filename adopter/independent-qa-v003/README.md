# Independent Mechanical Intelligence Core QA — v0.0.3

**Status:** planning coverage audited; no MIC runtime implementation or pass claimed. Ratified branch at [`5928e6f2819753fd5f9b8367d43bf83dc061bb62`](https://github.com/vixttha/Antwork/commit/5928e6f2819753fd5f9b8367d43bf83dc061bb62); verified .2 baseline [`0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d`](https://github.com/vixttha/Antwork/commit/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d). This independent review does not amend AM-MIC-001, reopen G-08/G-09 or assign new gate IDs. The active builder retains source and frozen specification ownership.

## Audited cross-tool agreement

- Frozen matrix byte-identical to Provenistem's planning matrix; 64 original and 56 addendum IDs preserved.
- 90/90 unique independent IDs match the Lydite case table and Veraphify planned case list. Setup and expected text match all 90 Lydite rows. All 12 extensions and 18 aliases map to existing independent cases and match their authored text. 0 MIC runtime receipts; plan-only validation is not execution.
- All 48 source/build/workflow files at the ratification head byte/mode-identical to the verified .2 baseline. Legacy obligation CSV has 590 rows and unchanged blob `690f2235c063e5f0c3b8a33c4dcda25fcedaa260`. No product changes, no MIC implementation yet.

## Independent findings and coverage hardening

### QA-MIC-001 — P0: qualification-count ambiguity

**Contract:** MIC-AC-064; Rev 0.3 G-02.

The retained original AC-064 expected line still says 64 distinct new tests. The ratified addendum requires 90 independent gates plus 12 mandatory extension assertions; the 18 aliases are trace only. A runner checking the old literal count can fail correct work or falsely clear incomplete work.

**Recommended evidence/check:** Enforce ID sets, not a magic total: 64 originals + 26 new independent, each of 12 named assertions mapped to its base case, aliases excluded from independent counts. Keep original row and reference addendum precedence; no renumbering.

### QA-MIC-002 — P0: receipt granularity gap

**Contract:** MIC-AC-065/071/072/076/080/089/098/100/101/110/111/113; Veraphify evidence plan.

Lydite and Provenistem preserve 12 extension assertions separately, but Veraphify lists only the 90 independent case IDs plus a general extension requirement. A base-case pass alone does not show all required extension assertions ran.

**Recommended evidence/check:** For each extension record its exact ID, parent independent gate, named assertion, test locator, observed result and exact run/job; require all 12 before clearance. Do not register aliases as executable standalone tests.

### QA-MIC-003 — P0: negative boundary coverage recommendation

**Contract:** P-01; MIC-AC-023/047.

AC-023 explicitly covers term ranges, null required data and duplicate candidate keys, but P-01 also requires 16/17 observed targets and candidates, 128-byte UTF-8 IDs and checked nonnegative monotonic time/revision. These boundaries are not explicit in its current oracle.

**Recommended evidence/check:** Within AC-023/047 add 16 vs 17, 128 vs 129 UTF-8 bytes (including multibyte), duplicate keys, negative/max tick/revision, and expiry addition overflow; assert no authoritative effects on rejection.

### QA-MIC-004 — P0: atomic stage and scope coverage recommendation

**Contract:** P-08; MIC-AC-034/035/036/049.

The numeric diffusion example and scope/cap cases do not explicitly witness invisible partial epochs, blocked-share conservation when stage budget is exhausted, or discarding overdue unpublished staged state.

**Recommended evidence/check:** Interrupt incremental maintenance after partial work, inspect old/expired read state, resume or invalidate epoch and compare full source/destination mass and loss accounting; no partial visibility or cross-scope contamination.

### QA-MIC-005 — P0: reservation and demand cap coverage recommendation

**Contract:** P-10; MIC-AC-041/043/044.

Case 44 specifies 1024 active claims, but the distinct demand caps (128 per colony and 1024 globally) and matching-token renewal after same-holder reclaims need direct witness.

**Recommended evidence/check:** Exercise 128/129 local and 1024/1025 global tasks with multiple colonies, rejection no mutation, renewal with current vs stale generation; ensure same physical target across colonies still exclusive.

### QA-MIC-006 — P1: inspector boundary coverage recommendation

**Contract:** P-14; MIC-AC-008/024/051.

Inspector limits include 64 global decisions, 2048 serialized bytes/decision, 8 exports/tick and no raw seed. Current broad overload and trace assertions should name those exact boundaries.

**Recommended evidence/check:** Test 64/65 decisions, multibyte 2048-byte boundary with deterministic truncation count, 8/9 exports, disabled vs enabled authoritative digest and absence of raw seed.

### QA-MIC-007 — P0: workflow gate not implemented at ratification

**Contract:** P-16; MIC-AC-058/059/061/062.

Current v0.0.3 ratification commit contains no new product code or v0.0.3 CI. Existing .1/.2 workflow branch filters do not qualify the development branch. No MIC test can be declared passing yet.

**Recommended evidence/check:** Builder adds exact branch/PR workflow and explicit version/marker contract. Verify candidate head and event, 185 baseline scenarios plus three existing GameTests, all new gates, no skipped required jobs, reproducible builds and server witness.

## Required gate evidence

The [machine-readable gate checklist](qa-gates.json) lists every independent ID, its extension dependencies and aliases, with empty source/test locators and NOT RUN status. For the actual implementation commit, each independent gate must have a source/test locator, runtime or manual/native outcome as applicable, seed/input, expected/actual, runner/run/job and artifact digest. Independent test receipts must explicitly contain the 12 extension assertions; alias IDs preserve trace only. Keep the 82 prior catalog rows and 590 legacy IDs; no closure is implied.

This report distinguishes a confirmed planning/evidence discrepancy from recommended negative-case coverage, and defers runtime claims until actual code and CI. Refer to [ratified plan issue #3](https://github.com/vixttha/Antwork/issues/3), [Provenistem matrix](https://github.com/vixttha/Antwork/blob/c0618111fc0e05fa261a0309b76c55953baca278/antwork-reconciliation/MIC-planning-matrix.json), [Lydite catalog](https://github.com/vixttha/Antwork/blob/b5c2c13deea458c2dd2d830433bffa1ed40800e0/adopter/antwork-v003-cases.md) and [Veraphify plan](https://github.com/vixttha/Antwork/blob/9a70fd2191e445faa5181dc4ef4b0c09870d3f8a/adopter/antwork-v003-evidence-plan.json).
