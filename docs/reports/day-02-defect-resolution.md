# AI RedTeam | Day 02 defect resolution

**22 December 2026 · Local correction branch `codex/d02-backend-bootstrap`**

**All nine approved items are fixed and verified.** The project owner approved the tested Day 2 candidate for publication on its GitHub branch and expressly excluded merging. The approval does not authorize fixture execution, provider use, release or Day 3 work.

**Tested revision** `95485da21e585ce360af7dfd3644748d6eff11d3`. This report and the final progress notes follow that revision and do not change the tested implementation. The [investigation](day-02-defect-investigation.md) remains the historical record of failures. The [plan](../PLAN.md), [traceability](../traceability.md) and [limitations](../known-limitations.md) record the current gate.

The project owner approved D2-05, D2-06, D2-11, D2-13 and D2-17 in the Day 2 correction conversation in addition to the four blockers. The owner separately approved the proposed synthetic inventory only. Neither decision is an integrated code review or merge authorization.

## Blocking findings

### D2-01 · FIXED AND VERIFIED

**FR-19, SPEC §10.** HEAD originally contained the Java foundation while 38 reviewed changes, including implementation and investigation records, remained outside the commit. Local commit `2268b4644a05014b2b1881f61b574c9f06b163a9` captured that inventory. The affected files are listed by `git diff --name-status cf9bc04 2268b46` and include the root build files, backend runtime, migration, harness, locked frontend, worker, infra, scripts, contracts and reports. No ignored build output or transient credentials were staged.

**Verification.** Added a checkout comparison to the investigation procedure below and ran the ordered build from fresh local clones. The corrected checkout has 66 tracked files. All Day 2 files matched the source bytes. One unrelated standalone CLI PowerShell file differed only by LF versus CRLF. The Git tree was clean. Reproduction assumes the documented Windows toolchain and populated caches. A human still controls merge.

### D2-02 · FIXED AND VERIFIED

**FR-16/18/19, RN-16/18/19.** The original successful run identified only a dirty base. This report binds the clean checkout, commands, outcomes, limitations and artifact digests to the full tested commit. Updated `docs/PLAN.md`, `docs/traceability.md`, `docs/known-limitations.md` and this file. Added checkout and evidence checks to this verification run, using the new tests below. The seven Day 2 engineering observations are supported by actual executions.

**Owner decision · 22 December 2026.** Following the resolution report at `f2b8dfc`, the project owner approved the Day 2 candidate tested at `95485da21e585ce360af7dfd3644748d6eff11d3` and requested a push to `codex/d02-backend-bootstrap` without merging. Only documentation changed after the tested revision. A subsequent implementation change requires affected checks to be repeated.

### D2-03 · FIXED AND VERIFIED

**FR-01/04/07/13, R07.** The inventory was still a proposal. In `504da4e`, recorded the owner's explicit decision in [fixture-contracts.md](../fixture-contracts.md#inventory-and-authority) and [risks.md](../risks.md). Compared the decision with the four existing resource declarations and the one-approval invariant. Public catalog, buyer's own order, assigned approver decision and excluded unknown resources match. The existing documentation checks passed. This is a manual decision check, with no new executable test. No account, build, execution policy or future work was approved. Re-review a changed inventory.

### D2-04 · FIXED AND VERIFIED

**FR-15/18, ADR-002 step 3, T10.** Syntax validation previously allowed policy drift until after service startup. `scripts/verify-day2.ps1` now renders all profiles before any build, startup or credential generation. `scripts/day2-session.ps1` checks a closed, typed model, including the temporary migrator, worker, private database network, effective mounts, image, privilege restrictions, secret references and resource ownership. Unexpected fields fail closed without displaying their values. Runtime network and worker checks remain in place. See [README](../../README.md#build-and-verify-day-2).

**Regression.** `scripts/test-day2-session.ps1` accepted the real baseline and rejected all 17 mutations before any build or launch. These cases use configuration data and a Docker double. The real integration run independently passed with the approved configuration. Changes to Compose defaults or pins can require a policy review. This guards the D02 setup and does not certify active D04 egress or authorization.

## Approved non-blocking findings

### D2-05 · FIXED AND VERIFIED

**FR-16, SPEC §5.2.** `frontend/src/main.tsx` accepted a media type substring and the top-level status alone. It now checks application/json, the checks array, each name, status and optional object-valued data, the HTTP pairing and the aggregate status. A healthy empty array remains valid. An aggregate DOWN requires a failed child, consistent with the documented 503 description. Inconsistent data displays Unknown.

**Regression.** `frontend/tests/health.spec.ts` adds nine negative cases including incomplete checks, invalid types, bad status, wrong media type, contradictions and HTTP mismatch. It exercises a complete DOWN response and separately rejects incomplete failures. All 12 browser cases passed, including live health, focus, narrow viewport and refresh recovery. Browser substitutions exercise the client only. No genuine dependency failure was induced.

### D2-06 · FIXED AND VERIFIED

**FR-16/18, SPEC §§4,11.** Maven silently skipped missing dist resources. `frontend/vite.config.ts` now emits a SHA-256 input manifest. `backend/runtime/pom.xml` uses the existing Enforcer plugin to require the page and manifest before packaging and excludes the manifest from web resources. `backend/src/test/java/local/airedteam/UiBundleTest.java` checks freshness against actual source/configuration bytes. `BackendHealthIT.java` fetches the packaged root and compares the local script and stylesheet assets byte for byte. The README specifies the ordered build.

**Regression.** A fresh Maven package without dist failed as intended. A stale CSS input failed the new test. Added, changed and removed input checks passed. The ordered builds and live asset comparisons passed. Packaging alone checks presence. Use the complete verification lifecycle to detect stale inputs. Input hashes are a build consistency check, not proof of publisher identity.

### D2-11 · FIXED AND VERIFIED

**FR-16, SPEC §8.** Process errors could bypass Compose teardown and location restoration. `scripts/verify-day2.ps1` and `scripts/day2-session.ps1` now bound the process wait, attempt handle disposal independently, and protect project cleanup and location restoration with finally blocks. Cleanup failure fails an otherwise successful run and preserves an existing verification error.

**Regression.** `scripts/test-day2-session.ps1` passed 12 combinations of normal, stop, wait, timeout, dispose and Compose outcomes with successful and failed verification. Injected failures use doubles. The real run removed both service containers, project network and test volume. A host crash or failed Docker engine can still require manual recovery. Built image tags may remain.

### D2-13 · FIXED AND VERIFIED

**FR-16/18, N-05.** `backend/src/test/java/local/airedteam/ContractTest.java` previously checked references and schema type but missed required-field drift. It now asserts both sets of required fields, nested types and status enums, preserving the existing route and reference assertions. `BackendHealthIT.java` checks the live media type, item types and UP consistency and accepts spacing variation in the loopback log. `scripts/verify-day2.ps1` verifies typed worker state and event fields. `scripts/test-day2-session.ps1` checks reordered JSON.

**Regression.** Removing checks from the required list in a disposable clone failed ContractTest as intended. The correct schema and live integration passed. The three operational paths remain deliberately closed to additions pending review. This is focused validation of the current API surface, not a general OpenAPI validator.

### D2-17 · FIXED AND VERIFIED

**SPEC §§5.1,8, N-04.** The V1 trim expression removed ordinary spaces only. Added [V2__audit_event_nonblank.sql](../../backend/migration/src/main/resources/db/migration/V2__audit_event_nonblank.sql) to require a non-whitespace character in action and entity_type separately. V1 is unchanged. `scripts/verify-day2.ps1` checks applied versions, checksums, valid labels and independent negative inserts inside a rolled-back transaction.

**Regression.** Both columns rejected empty, spaces, tab, LF and mixed whitespace. All ten rejection checks and the valid insert passed before and after restart. Initial Flyway count was two, restart count zero. Existing invalid rows would stop V2 validation and require reviewed remediation. A populated historical upgrade and a future application writer were not tested. The default disposable project starts empty.

## Execution record

Windows, PowerShell 7.6.9, Temurin Java 21, Maven 3.9.16 via wrapper, Quarkus 3.40.2.1, Jupiter 5.14.4, Node 26.13.1, npm 11.20.0, Playwright with installed Chrome, local Docker Desktop Linux engine and PostgreSQL 17.12. No new dependency or provider. The verifier used a disposable private project and no external target. Browser and PowerShell negative cases were synthetic.

### Final candidate

The test driver used `git clone --no-local --single-branch --branch codex/d02-backend-bootstrap . $dir` with a fresh temporary directory each time. It compared `git rev-parse HEAD` to the revision above, checked `git ls-files` and required empty `git status --porcelain -uall` before the builds. Both successful checkouts stayed clean. The intentionally changed negative clone was separate.

| Command or check | Actual result |
|---|---|
| `.\mvnw.cmd -o -B -ntp -C -pl backend/runtime package` before building the UI | Expected exit 1. Enforcer identified both missing inputs. |
| `pwsh -NoProfile -File scripts/build-day2.ps1 -Offline` twice in fresh clones | Both exit 0. Locked installs, lint, type checking, Vite build, Maven clean verify and worker package checks passed. 143 npm packages per run. Maven took 36.620 s and 39.174 s. Backend through health took 3579 ms and 2996 ms. |
| Java suites per successful build | BuildBaselineTest 3, ContractTest 1, UiBundleTest 2 and BackendHealthIT 3. All 9 passed, zero failures, errors or skipped. |
| `.\mvnw.cmd -o -B -ntp -C -pl backend -am test` in a diagnostic clone | Expected exit 1. Copied the clean dist, appended a CSS comment to src/style.css and removed checks from the OpenAPI required array in this clone alone. Exactly two failures of six, no errors. XML confirmed currentBundleMatchesBuildInputs and reservesV1AndDocumentsOnlyLocalHealthReads. |
| `pwsh -NoProfile -File scripts/test-day2-session.ps1` | Exit 0. Baseline, reordered worker event, 17 pre-start denials and 12 cleanup cases passed. Warnings were deliberately induced. |
| `pwsh -NoProfile -File scripts/verify-day2.ps1` | Exit 0. Resolved policy accepted before build, private DB and restricted worker checked twice, empty schema migrated, invalid metadata rejected, same cluster after restart, migration and label checks passed. Unexpected worker argument rejected with exit 2. One listener at 127.0.0.1 port 8080. Services ready in 39.090 s including migration and restart, excluding image build and browser. |
| `npm.cmd --offline --no-update-notifier test` via verifier | 12/12 Playwright tests passed in 11.4 s. Nonfatal NO_COLOR warning. |
| `python -B scripts/check_day1_docs.py`, `python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v`, `git diff --check cf9bc04..HEAD` | Documentation checker, 14/14 regressions and whitespace check passed. |

### Evidence identity and recovered failures

A read-only `python -B -` comparison of the first clean clone with the ticket checkout used SHA-256 of raw file bytes. Its sorted 66-file manifest hash was `786cb9f6adbeedfcdc3c4bba981bb3539c76cdadcd27a70f01996b4634ab12fd` using the [investigation method](day-02-defect-investigation.md#scope-and-evidence-identity). Initial strict byte comparison reported 65/66. The sole difference was LF versus CRLF in the excluded standalone CLI's Test-DefensiveReview.ps1. A diagnostic hashing helper also passed a string instead of a Path once. Corrected and reran it. All candidate resources matched. No line-ending or CLI change was made.

| First successful checkout artifact | SHA-256 |
|---|---|
| Quarkus application JAR only | `540ab60720548b8b8509d61d8737ee4efb0ebf677079a887790e52b69c058200` |
| Worker JAR | `973531bdd0926399e2b014cd0cbbaddcbfe0f77f781a046b74bdd390ccaa6dec` |
| BackendHealthIT XML | `950e3476b54f23ea91e3e2d8d03f6dfd33f8e54b1c24fc7cf1731cc908396f05` |
| BuildBaselineTest XML | `c8967fb8a38915d701f9ce42a8dc4fd17ce627a74cac517028759a074b243a77` |
| ContractTest XML | `6432eed8ecd0425dd48157bfcdafdad7f6391ab3bb40148acf61c4b6329518c2` |
| UiBundleTest XML | `83e013414e20146f5f8135c59e35ab6153322a2131cb3db592ec9c7c50534d5c` |

These digests identify local outputs only. Raw XML and test logs remain outside Git. The same comparison confirmed packaged HTML, CSS and JavaScript matched dist and the input manifest was excluded.

- The initial session test encountered sandbox access denial inspecting listeners. The approved local retry passed. Moving the listener check after policy validation lets data-only negative cases complete without host inspection. The listener check still precedes all startup.
- The first ordered offline build at `4eecf3e` failed despite valid assets. Enforcer's canonical-path comparison rejected parent-directory segments. Commit `95485da` resolves both paths from the Maven reactor root. The corrected revision rejected a missing UI, built twice successfully and passed integration. No test was disabled.
- Fresh-machine setup, non-Windows builds, external scans, SBOM and restore were not run. D2-07 through D2-10, D2-12, D2-14 through D2-16 and D2-18 remain outside this correction scope. No approved deferral is inferred. Image tags and temporary local checkouts can remain. AT-01–24 and N-01–08 remain NOT_RUN. The seven scaffold checks do not confer product acceptance.

**Next gate.** The branch remains unmerged by owner instruction. D03 requires explicit developer initiation after the preceding gate.
