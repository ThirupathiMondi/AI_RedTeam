# AI RedTeam | Day 02 defect investigation

**22 December 2026 IST · Independent QA and security review · D02 remains IN_REVIEW**

**Recommendation — Hold D03.** All seven local Day 2 scaffold observations were reproduced. The integrated sources still lack a reviewed Git revision. The verifier can start services before checking network policy, and the fixture inventory still awaits owner review. Passing the local smoke tests does not close those gates.

The [implementation report](day-2-implementation-status.md) and the supplied independent review describe the same candidate. This investigation covers the 16 independent review IDs plus two new observations. **12 of the original findings are CONFIRMED, 2 are INCONCLUSIVE and 2 are NOT TESTED.** Confirmed findings include process and evidence gaps. They are not all application failures. No active verification of targets, external assessment, provider call or Day 3 work occurred.

## Scope and evidence identity

- Governing records include [AGENTS](../../AGENTS.md), [SPEC](../SPEC.md) §§3–12, [PLAN](../PLAN.md) D02–D04, ADR-001 through ADR-004, [test matrix](../test-matrix.md), [traceability](../traceability.md), [risks](../risks.md), [fixture contract](../fixture-contracts.md) and [threat model](../threat-model.md). The Day 1 approval covers the documentation checkpoint. The standalone defensive CLI is outside the platform reactor.
- Input file `AI-RedTeam-D02-independent-review.md` SHA-256 `c722e09ae9662e5a147cce5ca7f802231faeddd05852f1c16984a11d31c3f881`. The register preserves the original four P1, nine P2 and three P3 ratings.
- Initial branch `codex/d02-backend-bootstrap`, HEAD `cf9bc04fb45d4b6b262b638e827cc3b1c358fa9c`. No staged diff. Eight modified tracked paths and 29 untracked paths including the implementation report. Before this documentation update, the 60-file W fingerprint matched §17 of that report exactly, `7d5da3b9161b4c9e862fa28b50fb124e64277f51a9a7dbb506253b825695de95`.
- The 44 files outside docs and the API contract (45 files total) hash to `b6795a489af252b02bf982760dd3c673672d01f8fd26dc2774ad3db07a08c72a`. Both digests use sorted forward-slash relative paths and UTF-8 lines of lowercase SHA-256 of raw bytes, two spaces, path and LF. These are content identifiers. HEAD alone does not contain the candidate.
- Two fresh temporary copies of W were created using `python -B -`, with SHA-256 comparison of every copied file. **A** ran the unchanged application and tests. **B** tested Maven packaging without prebuilt UI assets, then a single temporary OpenAPI mutation. No production source, test assertion, committed contract or acceptance status was changed. Only the report and required documentation notes were added to the working tree.
- Windows, PowerShell 7.6.9, Temurin 21.0.13.1+2, Maven Wrapper 3.3.4 targeting Maven 3.9.16, Node 26.13.1, npm 11.20.0, Vite 8.4.4, Chrome 158.0.8127.108, Docker Desktop local Linux engine 29.10.2, Compose 5.8.1, PostgreSQL 17.12. Existing developer caches were used. Runtime checks were confined to the loopback application and its private disposable test project.

## Day 02 acceptance and traceability

| PLAN D02 observation | Result | Evidence and limit |
|---|---|---|
| Repeated clean builds | PASS | A ran the documented offline build twice. Both installed 143 packages, linted, type-checked, bundled, ran Maven clean verify and checked worker packaging. Warm caches only. |
| Nonzero tests | PASS | Each run passed 4 Surefire and 3 Failsafe tests with zero failures, errors or skips. The first suite covers Java and contract structure. The second exercises the packaged process. |
| Empty DB, migration and restart | PASS | Verifier required zero public tables, V1 applied once, validation, non-superuser migration role, rejection of array metadata, unchanged cluster ID on restart and zero migrations reapplied. A separate committed synthetic row survived a second restart. |
| Health up | PASS | Combined, liveness and readiness each returned 200, application/json with UTF-8, UP and an empty checks array. Backend process health only. |
| UI loopback only | PASS | One IPv4 listener on 127.0.0.1 port 8080, alternate loopback override rejected in Java, browser smoke passed. No listener remained on that port after cleanup. |
| Isolated idle worker | PASS | Effective network mode none, non-root 10001:10001, read-only root, no privileged mode, mounts or published ports, ALL capabilities dropped, no-new-privileges, 80 PID limit, 128 MiB limit. One idle event, dispatch false, unexpected argument exited 2. |
| Recorded setup | PASS | [README](../../README.md) lines 26–47 match the tested ordered workflow. Direct Maven packaging has a separate defect. |

**FR-16 / RN-16** covers the health, logging, migration and setup slice. **FR-18 / RN-18** covers the separated runtime, worker, migration artifact and external test harness. **FR-15** has preliminary confinement only. **FR-19 / RN-19** has a working trace checker but incomplete handoff. N-01 and N-05 remain partial engineering work. A 53.113 s smoke observation cannot establish full workload performance. N-03, N-04 and N-08 require later authorization, evidence and review gates.

The React page displays only a manual health snapshot. The API reserves `/api/v1` and describes three health paths at the root. There is no business REST API, runtime database client, application audit writer, identity flow, fixture implementation, job dispatcher, evidence workflow, model adapter or report export. The worker intentionally waits on a latch. These are later deliverables. **AT-01–24 and N-01–08 remain NOT_RUN.** The browser tests cover scaffold behavior only. Two explicitly substitute upstream responses. There was no real dependency-generated 503 or AT-24 workflow.

## Findings by review ID

Classification addresses the precise observation. A missing repository record confirms an evidence gap only. It does not prove that an external decision was never made. Paths below are relative to the repository. Test codes refer to the command log.

### P1 · Entry and handoff blockers

| ID and status | Requirement and affected files | Observed behavior and cause | Expected behavior and correction | Regression risk |
|---|---|---|---|---|
| **D2-01 CONFIRMED** | FR-19, SPEC §10. Root and backend POMs, runtime, migration, worker, frontend, infra, scripts and contract. | G1 found only the baseline POM, BuildBaselineTest and two Python scripts in HEAD under the selected paths. The integrated delta is unstaged or untracked. | Include all intended source, lock, configuration and test files in a reviewable candidate. Compare a fresh checkout with the reviewed inventory. | High. Checkout or tracked-only review loses almost the entire application. |
| **D2-02 CONFIRMED** | FR-16/18/19, RN-16/18/19. `docs/traceability.md`, `docs/PLAN.md`, `docs/reports/day-2-implementation-status.md`. | G1 and V1. Fresh DB, worker and browser evidence now exists for W. There is still no integrated tested commit and corresponding human disposition. The record identifies a base plus local changes. | Bind sanitized outcomes, commands and reviewer decision to the complete revision. Repeat integrated verification there before human merge. | High. A different artifact could inherit the result. |
| **D2-03 CONFIRMED** | FR-01/04/07/13, PLAN D03, R07. `docs/fixture-contracts.md:3–24`, `docs/risks.md`. | G1. The inventory still says owner review pending. No matching receipt was found. No fixture was activated. | Record owner approval of the synthetic resource inventory, exposure, roles, invariants and local boundary before entry. Reset receipts, profile tests, hashes and frozen labels are D03 outputs. | High. A stale or unapproved policy would invalidate later results. |
| **D2-04 CONFIRMED** | FR-15/18, ADR-002 step 3, T10. `scripts/verify-day2.ps1:28–45,64–81,105`, `infra/compose.yaml`. | P1 and V1. The script runs config validation before launch but checks actual membership only after startup. The transient migrator is omitted. Two unsafe configuration variations passed syntax validation as data only. Current settings were independently checked before launch. | Evaluate resolved network, service, mount, port and privilege rules before startup, including the migrator. Keep effective runtime checks. Prove rejected configurations never start. | High. Future configuration drift could create exposure before rejection. No exposure was observed in this run. |

### P2 · Correctness and assurance

| ID and status | Requirement and affected files | Observed behavior and cause | Expected behavior and correction | Regression risk |
|---|---|---|---|---|
| **D2-05 CONFIRMED** | FR-16, SPEC §5.2. `frontend/src/main.tsx:13–27,42–46`, `frontend/tests/health.spec.ts:25–42`, `docs/api-contract.yaml:43–58`. | B1. Six synthetic cases showed Up. The function tests a substring in the media type and only the HTTP code and top-level status. It ignores checks and item shape. | Validate the declared media type and nested fields. Show Unknown for invalid success. Define consistency for contradictory child results. Keep empty arrays valid and use a complete DOWN test response. | Medium. Operators can see false readiness. No dispatch action depends on the page today. |
| **D2-06 CONFIRMED** | FR-16/18, SPEC §§4,11. `backend/runtime/pom.xml:41–50`, `scripts/build-day2.ps1:17–35`, `BackendHealthIT.java:50–68`. | M1. In B, Maven skipped absent dist, passed 7 tests and packaged zero UI index entries. Resources are copied opportunistically and tests call only health paths. A included the UI. | Require current assets in the integrated package and verify the root page and every referenced asset. Clearly distinguish an intentional backend-only build. | Medium. Broken UI can ship with green Java tests. Stale-asset reuse was not separately tested. |
| **D2-07 INCONCLUSIVE** | ADR-002 steps 1–2, R02/R04/R13, N-05. Wrapper, POMs, npm lock, Dockerfile, Compose and limitations. | S1. Key pins and local resolution agreed. No complete transitive/plugin license inventory, image verification chain or current scanner record was located. A prior pre-install review cannot be inferred. | Preserve effective graphs, notices, provenance, checksum rejection, scan scope, database dates and owner disposition of exceptions. | Material release uncertainty. No specific vulnerable dependency or license violation established. |
| **D2-08 CONFIRMED** | FR-18, ADR-001, N-05. `backend/pom.xml:49–71`, `scripts/build-day2.ps1:29–34`, `BackendHealthIT.java:40–47`. | M1/S1. Harness discovery and the single worker class are checked. Production modules reported no local tests. No comprehensive import, ownership or coverage rule was present. | Add boundary checks and negative import examples as modules appear. Require discovery for designated suites and measure domain/policy coverage when those modules exist. | Medium. New coupling or absent tests can escape current checks. No cycle or measured coverage shortfall established. |
| **D2-09 CONFIRMED** | SPEC §§5.1,8, N-04, ADR-004. `infra/init.sql`, `backend/migration/src/main/resources/db/migration/V1__audit_event.sql`, verifier lines 14–16,82–96. | SQL1. V1 admitted unknown object keys. Only postgres and migration_owner could log in. Table owner has UPDATE and DELETE privileges. The negative insert uses postgres. No app role exists. | Before application writes, use a distinct append-only role and allowlisted metadata. Verify insert and denied mutation as that role. Maintain versioned migrations. | Medium. Risk arises if ownership credentials are reused. No unauthorized application write was demonstrated. |
| **D2-10 CONFIRMED** | FR-16, T05, AT-16. `Migrate.java:10–32`, `IdleWorker.java:9–15`, `BackendHealthIT.java:92–129`, runtime properties. | E1. Worker and migration failures are plain text. All four negative cases returned generic errors without the diagnostic marker or application stack frames. Backend checks cover startup and bind rejection. | Emit structured safe reason codes. Test library failures and all future sinks with synthetic markers before claiming end-to-end redaction. | Medium. Failure events may be missed by structured consumers. No marker leak reproduced. |
| **D2-11 CONFIRMED** | FR-16, SPEC §8. `scripts/verify-day2.ps1:139–149`. | F1. The original cleanup body skipped Compose teardown and location restoration when a process double threw from Kill, WaitForExit or Dispose. Server teardown precedes the inner try/finally. Normal V1 cleanup worked. | Protect each owned resource with independent finally blocks. Preserve the original error and report cleanup failures. Retest each throw point and normal exit. | Medium. An exceptional exit could leave a test database and services running. No real orphan was created. |
| **D2-15 NOT TESTED** | ADR-003, R05/R06/R08, AT-13/14/17, N-03. Future identity, scope, worker and network modules. | No approved active fixture, role grant matrix or execution path exists. V1 shows idle restrictions only. | Keep dispatch disabled. Require the role decision, independent denial, session isolation and resource authorization evidence at D04. | Blocks active execution at D04. No unauthorized request was attempted. |
| **D2-16 NOT TESTED** | FR-06/13/17, R09, ADR-004. Future model adapter and comparison workflow. | No approved runtime model, budget or measured invocation located. No model contacted. | Obtain approval before use, enforce caps and keep unavailable and manual results distinct from real runtime results. | D11–13 demonstration and benchmark remain at risk. |

### P3 · Test maintenance and capacity

| ID and status | Requirement and affected files | Observed behavior and cause | Expected behavior and correction | Regression risk |
|---|---|---|---|---|
| **D2-12 CONFIRMED** | SPEC §4, ADR-002 R03/R04. `docs/adr/ADR-002.md`, `backend/pom.xml`, `BackendHealthIT.java`, `frontend/playwright.config.ts`. | M1/B1. ADR still calls the harness undecided. Actual harness uses standalone Jupiter 5.14.4, Java HTTP and Compose. Chrome channel uses the installed browser. No REST Assured or Testcontainers here. | Record the implemented approach, status of the named tools, browser version and notices. Retain the dated JUnit 5 decision. | Low now. Future test classpath conflicts or browser drift could make runs inconsistent. |
| **D2-13 CONFIRMED** | FR-16/18, N-05. `ContractTest.java:15–32`, `BackendHealthIT.java:34,121–127`, verifier lines 32–39. | M2. Dropping checks from the required array in B still passed ContractTest. Test checks schema type and references only. Startup and worker assertions also depend on exact formatting. | Test required properties, health item types, status combinations and live response compatibility. Parse typed state while preserving restrictive comparisons. | Medium contract regression risk. Formatting sensitivity remains a source observation. No log format change was induced. |
| **D2-14 INCONCLUSIVE** | R01/R05/R12, N-01. `docs/PLAN.md`, `docs/known-limitations.md`, `infra/compose.yaml`. | V1/SQL1. Startup succeeded on the accepted 8 GB host. One post-restart sample showed DB 20.93 MiB and worker 41.16 MiB. No sustained workload, identity or model profile, or actual effort ledger. | Measure the planned mix including host, JVM and browser use, load, latency and time remaining. Retain isolation if services must run selectively. | Schedule pressure is possible. Neither exhaustion nor adequate sustained capacity was established. |

### Additional observations outside the review

| ID and status | Requirement and affected files | Observed behavior and cause | Expected behavior and correction | Regression risk |
|---|---|---|---|---|
| **D2-17 CONFIRMED · P2** | SPEC §5.1 AuditEvent, §8, N-04. `backend/migration/src/main/resources/db/migration/V1__audit_event.sql:4–5`. | SQL1. A tab alone and LF alone were accepted as both action and entity_type. Empty and space-only strings were rejected. The trim check removes ordinary spaces and misses these whitespace characters. | Require meaningful nonblank action and entity names. Validate allowed identifiers at the writer and tighten both constraints in a forward migration. Test the fields independently with spaces, tabs, newlines and valid identifiers. | Medium. Semantically empty records impair audit searches. Review existing rows before tightening constraints. |
| **D2-18 CONFIRMED · P3** | FR-16, R01. `scripts/verify-day2.ps1:6–7,64–65,145–148`, `infra/compose.yaml:21–50`. | V1. Successful teardown removed containers, private network and volume. Two project-specific local image names remained. Each run generates a new project name and builds two implicitly named images. | Document image retention or adopt a bounded policy for test-owned images. Verify repeated runs preserve unrelated projects. No image removal was attempted. | Low. Local tag accumulation is confirmed. Actual disk growth is unknown because layers may be shared. This is housekeeping debt, not a running service. |

## Command log and diagnostic evidence

Commands below ran on 22 December. Relative paths use the repository root for G1 and documentation checks, copy A for integration, and B for isolated packaging and mutation tests. Diagnostic labels identify temporary checks and do not add product acceptance cases. Runtime project names, host paths, raw logs and credentials are omitted.

### G1 · Repository and requirements

Ran `git status --short --branch -uall`, `git rev-parse HEAD`, `git log -3 --oneline`, `git diff --cached --stat`, `git ls-tree -r --name-only HEAD -- backend worker infra scripts frontend`, `git ls-files --cached --others --exclude-standard -z` and `git diff --check`. The initial tracked whitespace check passed. W matched the prior review. Inspection covered both reports, governing documents, POMs, worker, backend, migration, frontend, tests, Docker inputs and both PowerShell scripts.

### S1 and M1 · Builds and packaging

- A ran `pwsh -NoProfile -File scripts/build-day2.ps1 -Offline` twice, both exit 0. Maven 40.670 s and 37.412 s. Packaged health BOOT_MS values 3520 and 3154. BuildBaselineTest 3/3, ContractTest 1/1 and BackendHealthIT 3/3 per run. Worker artifact checks passed for IdleWorker only and java.base only. Each build used npm ci with scripts ignored, lint, TypeScript no-emit, Vite, then Maven clean verify.
- B ran `.\mvnw.cmd -o -B -ntp -C verify org.apache.maven.plugins:maven-dependency-plugin:3.9.0:tree` before any UI build. Maven reported BUILD SUCCESS in 1:00 with 7/7 tests. `jar tf backend/runtime/target/quarkus-app/app/backend-runtime-0.1.0-SNAPSHOT.jar` filtered for `^META-INF/resources/index.html$` returned zero matches. The supported ordered build copied three resources and served the page.
- Observed Quarkus core 3.40.2.1, Flyway core 12.0.0, pgJDBC 42.7.14 and Jupiter 5.14.4. `python -B -` compared manifest and lock data. All 12 direct pins matched and 169 non-root entries had integrity fields. `Get-Command trivy,syft,grype,gitleaks -ErrorAction SilentlyContinue` returned no tool names. No scan, SBOM, checksum-rejection exercise, complete license review, empty-cache installation or non-Windows build was performed.

### M2 · Temporary contract mutation

Only B's `docs/api-contract.yaml` changed after M1, replacing `required: [status, checks]` with `required: [status]`. No assertion was modified. `.\mvnw.cmd -o -B -ntp -C -pl backend -am "-Dtest=ContractTest" test` exited 1 in backend-runtime because no test matched the selector there. The harness had not run. Retried with `.\mvnw.cmd -o -B -ntp -C -pl backend -am test`. All four unit tests passed, including ContractTest, despite the missing requirement. This is a failed negative control, excluded from clean build counts.

### P1 and V1 · Preflight, live integration and cleanup

- `docker context inspect --format '{{.Endpoints.docker.Host}}'` selected the local Desktop Linux named pipe. `docker version --format '{{.Server.Version}}'` first failed with named-pipe permission denied. Approved local retry succeeded. `docker image inspect` with the two exact tag-plus-digest references from Compose and Dockerfile initially returned “No such image” for both. `docker image ls --digests` showed the PostgreSQL manifest locally. The verifier subsequently resolved the pinned inputs and built successfully.
- `docker compose --project-name airedd02qa --file infra/compose.yaml --profile migration config --format json` passed an independent check before launch. Only DB and migration used the internal data network, worker networking was disabled, no privileged services or published ports, both Java services read-only with dropped capabilities, expected DB data and read-only init mounts only.
- For each of two **data-only** input overrides, piped the YAML to `docker compose --project-name airedd02diagnostic --file infra/compose.yaml --file - --profile migration config --quiet`. One set migration read_only to false and the other set data internal to false. Both exited 0. Neither configuration was built or launched. The verifier has no corresponding semantic guard before its up command.
- A ran `pwsh -NoProfile -File scripts/verify-day2.ps1 -KeepRunning`, exit 0 after normal interactive completion. This created a fresh isolated Compose project, tested the DB, restricted idle worker, JVM and browser, and kept the local session available for SQL1, B1 and E1. Time from Compose startup to health was 53.113 s including migration and restart, excluding image build and browser. The browser emitted a nonfatal NO_COLOR/FORCE_COLOR warning.
- After returning Enter, project-filtered `docker ps -a`, `docker network ls` and `docker volume ls` with `--filter "label=com.docker.compose.project=$p" -q` returned no IDs. `docker image ls --format '{{.Repository}}'` filtered to this project returned the worker and migration names. No listener on 8080 remained.

### SQL1 · Persistence and negative SQL

For the verifier's own disposable project only, `$p` was its runtime-generated identifier and `$c` held `compose --project-name $p --file infra/compose.yaml --profile migration` as separate arguments. The engine, project label and internal network were checked again. SQL was sent through `$query | docker @c exec -T db psql -X -U postgres -d assurance -v ON_ERROR_STOP=1 -At`. This is an administrative schema diagnostic. No application-role authorization claim follows.

1. Checked `flyway_schema_history` for one successful checksummed V1, `pg_tables` for ownership and `pg_roles` for login roles. `has_table_privilege` returned true for migration_owner UPDATE and DELETE. No such mutations were attempted.
2. Inserted a synthetic event with explicit UUID, generated actor/entity/correlation IDs, action `qa.persist` and entity_type `synthetic`, using default metadata and timestamp. The insert committed. Used a separate transaction and PL/pgSQL exception blocks for duplicate key and constraint cases. Rolled back that transaction.
3. The duplicate key was rejected. Using the same test value in both text columns, empty and two spaces were rejected, single tab (hex 09) and LF (0a) were accepted. Metadata array and JSON null were rejected. An object with an unrecognized synthetic key was accepted.
4. Ran `docker @c restart db` and `docker @c up --wait --wait-timeout 90 --no-recreate --no-build -d db`. Compared `SELECT system_identifier FROM pg_control_system()` before and after. Identity matched. The following returned `1|1` and `1` respectively.

```sql
SELECT count(*),count(*) FILTER(WHERE action='qa.persist' AND metadata='{}'::jsonb AND occurred_at IS NOT NULL) FROM audit_event;
SELECT count(*) FROM flyway_schema_history WHERE success AND version='1';
```

`docker stats --no-stream --format '{{.MemUsage}}' $db "${p}-worker-1"` provided the one-time memory readings in D2-14. No backup/restore, migration upgrade or sustained benchmark was attempted.

### B1 · Browser and API

A ran `npm.cmd --offline --no-update-notifier test` from frontend through the verifier. All three Playwright cases passed in 6.6 s. Live status, keyboard dialog focus restoration, 360 px layout and refresh recovery were exercised. The existing invalid response and 503 tests use substitutions. The latter omits required checks.

The separate `node -` diagnostic used the installed Playwright Chrome channel with service workers blocked, a single allowed local origin and no model or target content. It first read the three documented paths live and then replaced only the next readiness response for each case using page.route, reloaded the packaged UI and read the summary and badge. No nonlocal page request was observed. The table records the synthetic cases, separate from live health.

| Synthetic readiness response | Actual badge | Assessment |
|---|---|---|
| 200 UP missing checks, checks object, item missing name, item with unknown status (four cases) | Up in all four | Invalid against the declared schema. False healthy display. |
| 200 UP with a DOWN child | Up | Inconsistent semantics accepted. The schema alone does not encode this cross-field rule. |
| 200 UP and empty checks with media type text/notjson | Up | Media type mismatch accepted. |
| Broken JSON, 503 with UP, local 302, delayed response beyond 5 s (four cases) | Unknown in all four | Safe fallback observed. |
| 503 DOWN and a named DOWN child | Down | Interruption displayed. |
| 200 UP with empty checks after the failures | Up | Recovery observed. |

### E1 and F1 · Error handling

- For E1 used `$inputValue | docker @c run --rm -T --no-deps $entry @extra` with a blank line, a malformed synthetic string and an unexpected argument for migration, then an unexpected worker argument. Exit codes were 1, 1, 1 and 2. All emitted the expected generic text. The synthetic marker and application stack frame prefix were absent from captured output. These migration failures occur before a DB connection. No missing-database, checksum mismatch, persisted log scan or full AT-16 test was performed.
- F1 used the reviewed finally body from `scripts/verify-day2.ps1` lines 140–148 in a separate PowerShell process with in-memory process and Compose doubles. The following is the temporary diagnostic. It calls no real Docker operation or server method. Results for normal, Kill, WaitForExit, Dispose and Compose failures were respectively `kill,wait,dispose,compose,pop`, `kill,error`, `kill,wait,error`, `kill,wait,dispose,error` and `kill,wait,dispose,compose,pop,error`. The first three injected process errors skipped both cleanup steps. This proves the branch behavior only.

```powershell
$ErrorActionPreference='Stop'
$src=Get-Content scripts/verify-day2.ps1
if($src.Count -ne 149 -or $src[138] -notmatch 'finally' -or $src[146] -notmatch 'Invoke-Day2Compose down'){throw 'reviewed block changed'}
$finish=[scriptblock]::Create(($src[139..147] -join [Environment]::NewLine))
function Invoke-Day2Compose { $trace.Add('compose'); if($case -eq 'compose'){throw 'simulated compose'} }
function Pop-Location { $trace.Add('pop') }
foreach($case in 'normal','kill','wait','dispose','compose'){
 $started=$true
 $trace=[Collections.Generic.List[string]]::new()
 $server=[pscustomobject]@{HasExited=$false}
 $server | Add-Member ScriptMethod Kill { $trace.Add('kill'); if($case -eq 'kill'){throw 'simulated kill'} }
 $server | Add-Member ScriptMethod WaitForExit { $trace.Add('wait'); if($case -eq 'wait'){throw 'simulated wait'} }
 $server | Add-Member ScriptMethod Dispose { $trace.Add('dispose'); if($case -eq 'dispose'){throw 'simulated dispose'} }
 try { & $finish } catch { $trace.Add('error') }
 Write-Output "$case = $($trace -join ',')"
}
```

### Documentation regression

The following checks ran from the repository root after the documentation updates. They do not change product acceptance statuses.

- `python -B scripts/check_day1_docs.py` — PASS. 20 FR, 24 AT, eight supplemental gates, six families, 12 threats, 190 local links, 15 days, 100 hours and 32 NOT_RUN.
- `python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v` — PASS, 14/14.
- `git diff --check` — PASS for tracked changes. A separate `python -B -` check passed for report whitespace, table structure, 18 unique issue rows and the unchanged 45-file source and contract fingerprint.

## Prioritized disposition

1. **Before D03**, close D2-01 through D2-04. Reconcile the complete revision, enforce pre-start isolation, capture sanitized rerun results and human review, and obtain the fixture owner's inventory decision. Checksums and local approval of the earlier foundation cannot substitute for that record.
2. **Correct current defects** in D2-05, D2-06, D2-11, D2-13 and D2-17. Add negative regression cases for response parsing, integrated packaging, teardown failures, required fields and whitespace-only labels. Track D2-18 as local maintenance.
3. **Resolve evidence gaps** in D2-07 through D2-10, D2-12 and D2-14 at their applicable gates. Reconcile tooling and licenses, add architecture tests, verify actual application roles and redaction when present, and measure capacity under realistic load.
4. **Preserve later gates.** D2-15 requires D04 authorization and isolation tests before dispatch. D2-16 requires separate model approval and measured evidence. No fixture or provider is approved by this report.

**Conclusion — D02 local smoke criteria reproduced. D02 remains in review and D03 entry is blocked.** The production implementation was left unchanged. The next ticket remains D03 after the outstanding gate and explicit developer initiation.
