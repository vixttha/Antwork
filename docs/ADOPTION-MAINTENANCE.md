# Adoption and maintenance — v0.0.2.32

## Current status after publication

The owner has separately authorized and published the exact [v0.0.2.32 stable release](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.32). The .31 section below is historical. .32 exact source `9e0308b01b1276869eeb3021b748da3677ff4ce5`, production run [48261438048](https://github.com/vixttha/Provenistem/actions/runs/48261438048), publication [48264290464](https://github.com/vixttha/Provenistem/actions/runs/48264290464). See [Issue #97](https://github.com/vixttha/Provenistem/issues/97) for the final installation census and handoff. Active feature development is retired; the product is active. No package bytes or earlier release evidence changed during this documentation reconciliation.

## Historical .31 authorized distribution

- [Official v0.0.2.31 release](https://github.com/vixttha/Provenistem/releases/tag/v0.0.2.31), non-draft/non-prerelease, exact tag and permanent branch `e7b82f8bed195b177ee0f447acdda0aee3e2ac37`.
- [Production public-runner validation](https://github.com/vixttha/Provenistem/actions/runs/48229136004) and [engineering laws](https://github.com/vixttha/Provenistem/actions/runs/48229136694): success.
- [Owner-authorized publication](https://github.com/vixttha/Provenistem/issues/93#issuecomment-7540679939), [publication runner](https://github.com/vixttha/Provenistem/actions/runs/48230847142): success; exact source/legal checks, retained-output preparation, uploaded asset byte readback, published tag verification.
- Package tree `21767d99d2a55cc732c8e29fe9b15b541960d92b`, manifest SHA-256 `aaff78cd64e26a845e58582f3e4aec11a800a4d72348685f8dba919f3f8274ce`.
- Basic SHA-256 `99409925703f93534e5e0ef660a60aaa1086683239795ad423756425e478d97c`; Tools `d946210a01d0724df5dc0a4def13c3fe1956c1a28138efa553edc0eb57a65d7b`; Full `a76f09fd6c369adafd073a821490e71e680fff2c753a57dce79833549ccdd124`. Matching candidate and production Ubuntu/Windows hashes; release API digests and draft asset downloads match.

At the original .32 qualification point, only .31 had separate distribution authority. The later owner authorization and .32 release recorded above establish the current exact .32 distribution under unchanged scoped terms and prior MIT rights.

## Actual permanent branch witnesses

| Adopter | Route and exact installed revision | Verification |
| --- | --- | --- |
| README HQ | Catalog-only to released .31 Tools; [af6db49f](https://github.com/vixttha/README-HQ/tree/af6db49f19957c3d1178f3673ddc97fb33aa1c6e) | [Public runner](https://github.com/vixttha/README-HQ/actions/runs/48231088607), [receipt](https://github.com/vixttha/README-HQ/blob/af6db49f19957c3d1178f3673ddc97fb33aa1c6e/PROVENISTEM-ADOPTION-RECEIPT.json) |
| Version Issues Hub | .23 Full to released .31 Full; [2c89db6c](https://github.com/vixttha/Version-Issues-Hub/tree/2c89db6cc9d9d436ca86f7b42a396fc0e953e771) | [Public runner](https://github.com/vixttha/Version-Issues-Hub/actions/runs/48231236825), [receipt](https://github.com/vixttha/Version-Issues-Hub/blob/2c89db6cc9d9d436ca86f7b42a396fc0e953e771/PROVENISTEM-ADOPTION-RECEIPT.json) |
| A.R.C.H | .30 Tools to exact .31 source before publication; [4819f093](https://github.com/vixttha/A.R.C.H-Active-Retired-Continuous-History/tree/4819f0938587245bd9d5f2ee8c45bf574885a131) | [Public runner](https://github.com/vixttha/A.R.C.H-Active-Retired-Continuous-History/actions/runs/48229746906) |

README HQ: 13 ideas + 12 features, exact original record bytes and host-owned files preserved; both custom indexes archived byte-identically beside regenerated views; 25 missing upstream files added, one intentional README difference. VIB: 20 ideas + 14 features, all record/index bytes unchanged, 11 upstream-owned paths changed after exact old-source comparison. Both upgrades validated before guarded fast-forward of the same permanent branch; both main refs unchanged. A.R.C.H: 1 idea + 12 features, matching .31 Tools source, all 13 records and original host paths preserved according to its exact public run. Total 72 record instances in three actual hosts, not necessarily 72 globally unique records. No external evidence claim authenticated. These are same-owner actual host witnesses, not independent third-party human adoption. See [Issue #91 integration and adoption receipts](https://github.com/vixttha/Provenistem/issues/91#issuecomment-7540711443).

## Maintenance policy

- Freeze speculative features; no .33 until a demonstrated defect, compatibility/security issue or concrete adopter requirement merits a bounded change.
- Keep one canonical permanent Provenistem branch per host; maintain current compatible pins when useful. Do not forcibly synchronize all projects. Verify source/profile, branch head, license scope and local modifications. Resolve conflicts without rewriting history or modifying sibling branches.
- Preserve existing records, IDs, custom views, schemas, notices, historical evidence and host-specific paths. Do not automatically migrate external repositories, run blank-starter tests on populated hosts, or promote temporary qualification branches as additional installations.
- Reproduce failures in bounded public-runner fixtures without private host data; preserve ordinary Ubuntu/Windows regression and independent evidence checks. Actual host migrations require that repository's authority and guarded promotion.
- Official stable distribution is now .32; any successor requires separate exact distribution authorization. No new service, dependencies, mandatory agent or publication automation in the product.

Remaining projects have not all been migrated. Veraphify has multiple historical installation names and requires canonical-location reconciliation; private hosts must retain their own data boundaries. No independent human/third-party adoption witness or administrative branch-protection certification. Review branches and one-shot workflows retain evidence; they are not permanent installs. Issue #93 tracks checkpoint acceptance, not a new feature roadmap.
