# Build and troubleshooting

[Back to README](../../../README.md) · [Proof and artifacts](EVIDENCE.md) · [BNAI workspaces](WORKSPACES.md)

## Before you start

Use Git and JDK 25 (Temurin 25 was used on Ubuntu CI). The first build downloads Gradle and dependencies. Timing depends on network and hardware; the public runner's first-action replay measured 32 seconds for the Gradle task, not the entire setup or a user PC estimate. No separate Gradle install is needed. Pinned versions: [gradle.properties](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/gradle.properties), [Gradle wrapper settings](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/gradle/wrapper/gradle-wrapper.properties), [mod metadata](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/src/main/resources/fabric.mod.json).

## First action: isolate the checkout

In a new folder, not in the toolkit branch or a live builder workspace:

```bash
git --version
java -version
git clone --no-checkout https://github.com/vixttha/Antwork.git Antwork-foundation
cd Antwork-foundation
git checkout --detach 0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d
git rev-parse HEAD
./gradlew --no-daemon --console=plain unitTest
```

The revision command must print 0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d. The executable unit test is successful when `[ANTWORK_V002_UNIT_TESTS_PASSED] total=185` and `BUILD SUCCESSFUL` appear. On Windows use the same Git commands and replace the last command with the applicable shell below. The integrated run and replay used Ubuntu bash; Windows has not been replayed for this README draft.

| Shell | Unit command |
| --- | --- |
| POSIX / bash | `./gradlew --no-daemon --console=plain unitTest` |
| PowerShell | `.\gradlew.bat --no-daemon --console=plain unitTest` |
| Command Prompt | `gradlew.bat --no-daemon --console=plain unitTest` |

## Next: full reproduction

After the unit task passes, these tasks exercise the build and Minecraft GameTests:

```bash
./gradlew --no-daemon --console=plain clean build verifyFoundation
./gradlew --no-daemon --console=plain runGametest
```

The JAR is `build/libs/antwork-0.0.2.jar`. The first download may wait while Gradle resolves dependencies; wait for a terminal success marker. The product has no playable public release yet. Dedicated-server startup evidence uses a separate reviewed CI smoke step; do not mistake an indefinitely running development server for a failed build. See the [integrated CI definition](https://github.com/vixttha/Antwork/blob/0185b0a5ffdc81a410880f8aa3fdaeb8a584c62d/.github/workflows/v0.0.1-foundation-ci.yml).

## If something fails

| Symptom | Non-destructive next action |
| --- | --- |
| Java version mismatch | Check `java -version` and the configured JDK in your terminal, then retry with JDK 25 |
| Wrong branch or SHA | Inspect `git rev-parse HEAD` and `git status --short`; create a fresh disposable checkout if needed |
| Dependency download fails | Preserve the error; check connectivity and pinned dependency source before retrying |
| Unit marker or build success missing | Treat the run as failed or incomplete; capture command, commit, environment and output |
| Job expects a .1 JAR or V001 marker | Confirm the workflow revision; the obsolete post-merge workflow failed once and was corrected at the pinned .2 baseline |

Do not force-push, delete branches, reset someone else's checkout or remove existing files to repair a test. The `clean` Gradle task clears build outputs only in the intended disposable checkout; do not use destructive Git commands as troubleshooting shortcuts. Report defects in [Issues](https://github.com/vixttha/Antwork/issues) with a precise expected-versus-observed result. Useful contributions include reproducible bug reports, tests, documentation corrections and reviewed design feedback.
