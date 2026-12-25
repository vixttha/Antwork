# Independent initial candidate probes (not qualification)

Pinned source: 5f69b78137b3831bdca918c8f0f34d1a4f39b39e. The builder's initial checkpoint explicitly does not assert full MIC acceptance. These four negative probes check P-01/P-03/P-11/P-12/P-13 and the previously recorded clock/cap/authority coverage risks. They run against the exact pure Java core and candidate fixture helpers in a separate disposable checkout, not a modified product branch. Outcomes record observed contract gaps or not reproduced; green execution means the probes ran, not that the candidate qualifies. No source edits or obligation closures.

- QA-MIC-PROBE-01: dead navigation request accepted (P-03/P-11; direct fixture adapter API, integration not yet claimed).
- QA-MIC-PROBE-02: future scheduler input discarded by earlier tick (P-12 due handling).
- QA-MIC-PROBE-03: duplicate rejected before selector but same-tick corrected input no longer accepted (P-01/P-04/P-13; no commit claim, shows admission state consumption).
- QA-MIC-PROBE-04: negative tick reads signal deposited at later time (P-01/P-08 temporal validity; direct fixture API).
