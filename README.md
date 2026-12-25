# Antwork — Lydite Test Vault

Installed Lydite **v0.0.4** from the [official release](https://github.com/vixttha/Lydite-Test-Vault-Template/releases/tag/v0.0.4), pinned to `87d25d80d3154d295052412b64b29a0f0f152c27`. This dedicated tool-only branch contains the complete copy-in starter, inventory engine and Java/Bash modules for Antwork's approved Code Stack. MIT license is retained in [test-vault/LICENSE](test-vault/LICENSE).

- [Install receipt / exact file inventory](installation.json)
- [Catalog and instructions](test-vault/README.md)
- [Java module](languages/java/GUIDE.md) and [Bash module](languages/bash/GUIDE.md)
- [Evidence receipts](test-vault/evidence.md)

Run `python test-vault/validate_catalog.py` and `python tools/inventory.py` with Python 3.12. The included examples verify Lydite's own installation, not Antwork gameplay. Antwork's tests run on its separately pinned candidate; the builder's source and workflows remain untouched. Batch has no native Lydite module. Do not interpret sample tests or catalog checks as gameplay acceptance. Project-specific cases and execution receipts are separate follow-up work, not yet populated.

<!-- agent-capability:v1
{"schema_version":1,"id":"lydite","branch":"Lydite-Test-Vault","entrypoint":"README.md","scope":"Test catalog and execution receipts","required_ecosystem_tools":[],"authority":"owner","discovery":"read-only","versioning":"independent"}
-->
