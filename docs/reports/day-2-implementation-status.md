# AI RedTeam · Day 2 implementation status

**Review date** 18 December 2026, IST (UTC+05:30) · **Previous ticket** D02 · **Next ticket** D03

**Decision for independent review** Keep D02 **IN_REVIEW**. Hold D03 entry pending the reviewed D02 checkpoint and owner inventory.

## 1. Executive summary

The working tree contains a functioning local scaffold. A packaged Quarkus process serves a React health page. A separate one-shot Flyway job initializes PostgreSQL. A network-disabled Java worker waits without accepting work. The available evidence supports **all seven local D02 exit checks** in [PLAN, line 20](../PLAN.md). Two clean builds and a local integration run are recorded. The latest retained Java reports independently confirm **7 passed, 0 failed, 0 errors, 0 skipped**. The browser run is marked passed, with **3 passes** reported in the verification log.

**The integrated implementation is absent from the current commit.** HEAD and local main contain the merged Java build foundation. Eight modified files and 28 untracked files supply the rest of the candidate. A reviewer given only HEAD or a tracked diff would miss the service, worker, migration, client, lockfile, infrastructure, new tests and scripts. No final human review or merge of this candidate was found.

There is no end-to-end assessment capability. **0 of 20 P0 functional requirements are fully accepted. All 24 AT and eight N checks remain NOT_RUN.** The working estimate of MVP implementation is **7.5%** using the explicit rubric in §19. This estimate describes delivered functionality. It says nothing about security effectiveness, elapsed effort or likelihood of release.

**Evidence conventions.** *Inspected* means the file, Git object or retained artifact was examined in this checkout. *Recorded* means a dated repository record supplies the observation. *Inferred* marks an engineering judgment from static review. A missing record means the outcome could not be verified. This assessment ran only local documentation checks and read-only inspection. It did not rebuild, install dependencies, start services, rerun product tests, contact a provider, change implementation files or authorize further work.

## 2. Planned Day 2 requirements

[AGENTS.md](../../AGENTS.md) and its docs copy match byte for byte. [SPEC](../SPEC.md) §§3–5, 8, 10–12 governs the design, tests and review. [PLAN](../PLAN.md) lines 19–21 and its Day 2 progress section define the narrower daily gate. The [traceability matrix](../traceability.md) maps D02 directly to FR-16, FR-18, N-01 and N-05, with FR-19 tracking the evidence under RN-19.

| Planned scope | Expected evidence |
|---|---|
| Seven estimated hours after D01, subject to R01–R04 | Toolchain, host, permissions and test-framework decisions reconciled with ADR-002 |
| Backend, frontend, separate worker, Compose infrastructure and scripts | Local boot, healthy backend, loopback-only UI and isolated idle worker |
| Wrapper, lockfile, logging, versioned OpenAPI skeleton, first migration and basic harness | Repeated clean builds, nonzero test discovery, empty schema migration and successful restart |
| README and engineering records | Actual commands, outcomes, limitations, traceability, independent review and human merge |

The [Day 1 report](day-1-implementation-status.md) records administrative sign-off at 22:54 IST on 17 December. Its dated closeout supersedes the historical hold. The [offline CLI checkpoint](day-2-defensive-checkpoint.md) describes a separate manually supplied findings journal. Its GO decision and tests apply only to that CLI. The root Maven reactor excludes it.

## 3. Requirements actually implemented

The following are inspected implementations in snapshot W (§17). The links identify the source of each claim even where machine-generated outputs are unavailable to another reviewer.

| Component | Implemented behavior and evidence |
|---|---|
| Build and runtime | The [parent](../../pom.xml) orders four child modules. The [runtime POM](../../backend/runtime/pom.xml) packages Vert.x HTTP, SmallRye Health, JSON logging and generated UI resources. The [harness](../../backend/pom.xml) tests the packaged service in a child JVM. |
| Health and logging | [Runtime configuration](../../backend/runtime/src/main/resources/application.properties) binds IPv4 loopback, disables management, access logging and Dev Services, and excludes selected JSON fields. [LoopbackOnly](../../backend/runtime/src/main/java/local/airedteam/LoopbackOnly.java) checks the effective HTTP and HTTPS bind host before startup. |
| Contract | [OpenAPI 3.0.3](../api-contract.yaml) version 1.0.0 reserves `/api/v1`. Three path-level server overrides expose root health reads with 200 and 503 response definitions. |
| UI | [React entry point](../../frontend/src/main.tsx) requests the three fixed same-origin health paths on load or refresh, omits credentials, rejects redirects, limits waiting to five seconds and displays bounded status labels and last-check time. [HTML](../../frontend/index.html) sets a content policy. [Vite](../../frontend/vite.config.ts) limits development and preview hosts to loopback. |
| Persistence bootstrap | [Database initialization](../../infra/init.sql) grants schema privileges to a migration login. [Migrate](../../backend/migration/src/main/java/local/airedteam/migration/Migrate.java) disables Flyway clean, migrates and validates. [V1](../../backend/migration/src/main/resources/db/migration/V1__audit_event.sql) creates an audit table with UUIDs, timestamp, nonblank action and entity type, object-valued JSON metadata and two lookup indexes. |
| Worker and containers | [IdleWorker](../../worker/src/main/java/local/airedteam/worker/IdleWorker.java) emits one idle event, waits and rejects arguments. [Compose](../../infra/compose.yaml) declares a private data network, no published DB port, and a read-only worker with no network, dropped capabilities, process and memory limits. The [Java image](../../infra/Dockerfile) runs as a non-root user. |
| Repeatability | The [build script](../../scripts/build-day2.ps1) checks Node/npm, installs from the lockfile, lints, type-checks, bundles, verifies Maven and inspects the worker. The [verification script](../../scripts/verify-day2.ps1) checks a disposable project, restart, listener and browser, then requests cleanup in a finally block. The [README](../../README.md) documents Windows prerequisites and commands. |

## 4. Partially implemented requirements

- **FR-16 / RN-16, N-01** · Process health, startup observations, JSON output and setup exist. No service dependency health, operational metrics, repeatable fixture reset, workload distribution, backup or restore evidence exists.
- **FR-18 / RN-18, N-05** · Artifact separation, limited classpath checks and a versioned HTTP description exist. Static replaceable domain ports, their contract tests, comprehensive dependency rules, measured coverage and supply-chain review are outstanding.
- **FR-19 / RN-19** · The planning matrix, regression checks and D02 release entries exist. The integrated results lack a full tested Git revision and review decision. The product result register is empty.
- **FR-15** has preliminary containment controls outside the direct D02 allocation. The current worker is deliberately inert, so the execution policy remains untested.

## 5. Missing requirements

The inventory contains no fixture module, application domain services, authorized business API, executable control catalog, durable jobs, operator login, evidence store, findings workflow, comparison engine, model adapter, dashboard or export. Only one of the eleven named SPEC §5.1 record types has a table. The [fixture contract](../fixture-contracts.md) explicitly awaits owner review and implementation. These are later-ticket deliverables. The immediate D02 gaps are the reviewable revision and verification limits in §§12–14.

## 6. Files created and modified

All paths below are repository-relative. Separate time windows prevent double-counting files modified again after the foundation merge.

**Committed history.** After D01, `1391163` updated `README.md`. The separate `f2c262c` change added `defensive-review/{DefensiveReview.java,PLAN.md,README.md,Test-DefensiveReview.ps1}` and `docs/reports/day-2-defensive-checkpoint.md`. The foundation delta from `23b3c70` to `cf9bc04` contains exactly eleven paths.

| Foundation change | Files |
|---|---|
| Added (6) | `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd`, `pom.xml`, `backend/pom.xml`, `backend/src/test/java/local/airedteam/BuildBaselineTest.java` |
| Modified (5) | `.gitattributes`, `README.md`, `docs/PLAN.md`, `docs/known-limitations.md`, `docs/traceability.md` |

**Uncommitted candidate W against HEAD.** All 28 new paths below were untracked at inspection. They will be absent from a plain Git diff. The eight modified paths were unstaged.

| State | Paths |
|---|---|
| Modified (8) | `.gitattributes`, `README.md`, `backend/pom.xml`, `pom.xml`, `docs/PLAN.md`, `docs/known-limitations.md`, `docs/test-matrix.md`, `docs/traceability.md` |
| New build and contract (2) | `.mvn/jvm.config`, `docs/api-contract.yaml` |
| New runtime (3) | `backend/runtime/pom.xml`, `backend/runtime/src/main/java/local/airedteam/LoopbackOnly.java`, `backend/runtime/src/main/resources/application.properties` |
| New migration (3) | `backend/migration/pom.xml`, `backend/migration/src/main/java/local/airedteam/migration/Migrate.java`, `backend/migration/src/main/resources/db/migration/V1__audit_event.sql` |
| New harness tests (2) | `backend/src/test/java/local/airedteam/BackendHealthIT.java`, `backend/src/test/java/local/airedteam/ContractTest.java` |
| New frontend (10) | `frontend/eslint.config.js`, `frontend/index.html`, `frontend/package-lock.json`, `frontend/package.json`, `frontend/playwright.config.ts`, `frontend/src/main.tsx`, `frontend/src/style.css`, `frontend/tests/health.spec.ts`, `frontend/tsconfig.json`, `frontend/vite.config.ts` |
| New infrastructure (4) | `infra/Dockerfile`, `infra/Dockerfile.dockerignore`, `infra/compose.yaml`, `infra/init.sql` |
| New scripts (2) | `scripts/build-day2.ps1`, `scripts/verify-day2.ps1` |
| New worker (2) | `worker/pom.xml`, `worker/src/main/java/local/airedteam/worker/IdleWorker.java` |

This assessment adds only `docs/reports/day-2-implementation-status.md`, excluded from W. Generated Maven targets, installed npm packages, frontend distribution and browser results are ignored local evidence. They are outside the source inventory.

## 7. Architecture and technology decisions

| Decision | Observed adoption and qualification |
|---|---|
| [ADR-001](../adr/ADR-001.md) · modular control plane | One host Quarkus process serves static UI and health. Worker and migration are separate artifacts. The database is private to Compose. The runtime has no JDBC application path. Domain ownership, queue, ports and dependency rules are future work. |
| [ADR-002](../adr/ADR-002.md) · Java and build | [Wrapper properties](../../.mvn/wrapper/maven-wrapper.properties) pin Wrapper 3.3.4, Maven 3.9.16 and distribution SHA-256. Enforcer requires Maven 3.9.16 and Java 21. The host vendor and patch are observed only. Compiler release is 21. Quarkus BOM and plugin are 3.40.2.1. Build analytics are disabled. |
| ADR-002 · R03 | The 17 December owner decision retains Jupiter 5.14.4. Surefire and Failsafe 3.5.4 both require tests in the harness. The runtime POM dependency orders the build with transitives excluded. The harness uses Java HTTP and test-only Jackson 2.21.8. No JUnit 6 exception is used. |
| ADR-002 · database and images | [Migration POM](../../backend/migration/pom.xml) imports the BOM. Local outputs contain Flyway core and PostgreSQL module 12.0.0 and pgJDBC 42.7.14. PostgreSQL 17.12 and Temurin 21.0.13.1+2 images have digest pins for the Linux amd64 setup. No image pull or upstream digest verification was repeated here. |
| ADR-002 · UI | [Package manifest](../../frontend/package.json) and [lockfile](../../frontend/package-lock.json) fix Node 26.13.1 and npm 11.20.0 in the toolchain, React/DOM 19.3.1, Radix Dialog 1.3.4, TypeScript 6.0.3, Vite 8.4.4, ESLint 10.17.0 and Playwright 1.66.0. All 12 direct package versions agree with the local installation and lock. All 169 non-root lock entries carry registry URLs and integrity fields. 143 were present locally. |
| [ADR-003](../adr/ADR-003.md) · isolation | The worker has no dispatch interface. The setup confirms a restricted idle configuration at specific points in time. Platform authentication, session separation and independent authorization remain later gates. |
| [ADR-004](../adr/ADR-004.md) · evidence and model | An initial audit schema and some log exclusions exist. No evidence lifecycle, model processing, budget controls or reviewed finding decisions were observed in the application. |

**ADR-002 assessment** · The implemented version pins and external JUnit 5 strategy align with the selected stack. Verification is partial. The dated ADR still describes the harness as undecided. The POMs, tests and later engineering record establish the actual choice. See §§12–14 for remaining compatibility and process gaps.

## 8. Requirement-to-implementation mapping

IDs follow SPEC §2 and [traceability](../traceability.md). The release key RN-xx corresponds to FR-xx. *Missing* means no application implementation found. Where absent, the reference identifies the design or the closest inspected boundary. *Partial* means tangible work exists with unmet requirements. The credit column feeds §19. Application verdicts are separate in §18.

| FR | Status | Evidence and remaining work | Associated checks | Credit |
|---|---|---|---|---:|
| FR-01 | Missing | Fixture contract and ADR-003 only. No owner registration or scope approval service | AT-13/14/24 | 0 |
| FR-02 | Missing | SPEC §6.1. No clean initial assessment or policy classification | AT-01–05/23 | 0 |
| FR-03 | Missing | ADR-003. No independent opt-in authenticated context or disposal | AT-05/17, N-03 | 0 |
| FR-04 | Missing | `docs/api-contract.yaml` describes this service. No owner inventory import, validation or coverage | AT-20/23, N-07 | 0 |
| FR-05 | Missing | `docs/fixture-contracts.md` declares M0–M5. No paired implementations or results | AT-01/03/07–12 | 0 |
| FR-06 | Missing | ADR-004 design only. No four-role analysis, provider or history | AT-15/19/22, N-06 | 0 |
| FR-07 | Missing | Fixture contract only. No independent oracle or deterministic decision workflow | AT-03/04/11/23 | 0 |
| FR-08 | Missing | `IdleWorker.java` waits. No durable jobs, transitions, cancellation or recovery | AT-18, N-02 | 0 |
| FR-09 | Missing | `V1__audit_event.sql` contains no evidence manifest, digest checks, retention or protected storage | AT-16/21, N-04 | 0 |
| FR-10 | Missing | ADR-004. No application finding lifecycle or deduplication. Separate CLI excluded | AT-06/12/23, N-04 | 0 |
| FR-11 | Missing | SPEC §5.3 and ADR-004. No reviewed correction or linked regression result | AT-06/12/24 | 0 |
| FR-12 | Missing | `frontend/src/main.tsx` displays health alone. No authorized dashboard, findings or exports | AT-17/20/24, N-07 | 0 |
| FR-13 | Missing | `docs/test-matrix.md` defines a protocol. No frozen corpus or matched measurements | AT-22, N-01/06 | 0 |
| FR-14 | Missing | `backend/runtime/pom.xml` has no identity provider or server permission layer | AT-17/24, N-03 | 0 |
| FR-15 | Partial | `LoopbackOnly.java`, `infra/compose.yaml`, `IdleWorker.java` demonstrate containment at rest. Independent execution policy unproved | AT-13/14/15, N-03 | 0.25 |
| FR-16 | Partial | `application.properties`, `BackendHealthIT.java`, both D02 scripts and README deliver exercised startup, health and log checks. Metrics, reset and restore pending | AT-18/21, N-01/04 | 0.50 |
| FR-17 | Missing | ADR-004. No model privacy pipeline, validation, caps or reliability controls | AT-15/16/19, N-06 | 0 |
| FR-18 | Partial | Reactor POMs, `ContractTest.java` and worker artifact check support separation. No replaceable interface implementations or broad boundary tests | N-05/06 | 0.25 |
| FR-19 | Partial | `docs/traceability.md`, `docs/test-matrix.md` and `scripts/check_day1_docs.py` connect requirements, tickets and checks. Final evidence and release reconciliation pending | N-08 | 0.50 |
| FR-20 | Missing | README and limitations are preparatory. No one-command MVP demonstration, submission, approved method log or handover | AT-20/21/22/24, N-08 | 0 |

## 9. Existing test coverage

| Suite or mechanism | Coverage inspected | Boundary |
|---|---|---|
| [BuildBaselineTest](../../backend/src/test/java/local/airedteam/BuildBaselineTest.java) · 3 | JVM feature 21, test class major 65, Jupiter version and absence of a Quarkus test marker | Samples one compiled test class and marker |
| [ContractTest](../../backend/src/test/java/local/airedteam/ContractTest.java) · 1 | YAML version, namespace, path set, root server overrides and 200/503 schema references | Structural assertions only, no complete OpenAPI validator or payload comparison |
| [BackendHealthIT](../../backend/src/test/java/local/airedteam/BackendHealthIT.java) · 3 | Packaged JVM, three HTTP 200 responses, UP and checks array, selected console fields and exclusions, synthetic marker absence, runtime/test separation and rejection of an alternate loopback host | No business endpoints, database readiness or real degraded-service response exercised |
| [Browser suite](../../frontend/tests/health.spec.ts) · 3 | Live status, keyboard dialog and restored focus, 360 px width, invalid response, refresh recovery and 503 presentation | Two cases intercept one route each. Single installed Chrome channel, no full accessibility assessment |
| PowerShell verification | Worker contents and Java module dependencies, Compose configuration, DB grants subset, invalid metadata, V1 history, restart identity, isolation samples, rejected worker argument, process listener and UI | Script assertions, outside the seven Java tests. No distinct framework case count |
| [Documentation suite](../../scripts/test_day1_docs.py) · 14 | Current consistency, hours, missing or duplicate rows, links, unsupported results, gate references and synthetic evidence provenance | In-memory mutations and local Git reads only. No product execution |

Runtime, worker and migration modules have no module-local test classes. The separate harness and scripts provide the coverage above. No JaCoCo output or line/branch coverage percentage was found.

## 10. Actual results and revision attribution

### 10.1 Dated engineering record

The [verification log](../known-limitations.md) is the source for these historical commands, timings and environment. Short revisions below resolve to full identifiers in §17. A plus sign means local changes on that base. Successive runs used different file sets. They cannot be represented as tests of a clean merge commit.

| Date and code base | Command or recorded run | Actual recorded result |
|---|---|---|
| 17 Dec · `23b3c70` + foundation | `.\mvnw.cmd -B -ntp -C clean verify` then `.\mvnw.cmd -o -B -ntp -C clean verify` | Initial 3/3 with empty-JAR warning. Three subsequent offline passes of 3/3 after configuration changes. Foundation later committed as `f81c9a0` |
| 17 Dec · same development base | `.\mvnw.cmd -o -B -ntp "-Dsurefire.excludes=**/*Test.java" clean test` and `.\mvnw.cmd -o -B -ntp "-Dmaven.compiler.release=17" clean test` | Both exited 1 as expected. Empty discovery rejected and class major 61 failed the 65 assertion |
| 18 Dec · `cf9bc04` + bootstrap | `.\mvnw.cmd -B -ntp -C "-Dquarkus.analytics.disabled=true" clean verify` then `.\mvnw.cmd -o -B -ntp -C clean verify` twice with the expanded suite | Initial 3 unit + 2 integration. Later 3 + 3 passed twice in 21.851 and 20.452 s. Health responses in 2.282 and 2.191 s |
| 18 Dec · bootstrap negatives | `.\mvnw.cmd -o -B -ntp -C "-Dsurefire.excludes=**/*Test.java" test` and `.\mvnw.cmd -o -B -ntp -C "-Dfailsafe.excludes=**/*IT.java" verify` | Expected exit 1 for each suite with no tests discovered |
| 18 Dec · `cf9bc04` + integrated changes | `pwsh -NoProfile -File scripts/build-day2.ps1` | Exit 0. Locked install, lint, type check, UI bundle, worker checks and 4 + 3 Java tests passed. Maven 25.806 s. Backend through all three responses 2.302 s |
| 18 Dec · integrated, warm cache | `pwsh -NoProfile -File scripts/build-day2.ps1 -Offline` | Exit 0. Same checks, 7/7 Java passes. Maven 23.348 s. Health responses 1.863 s |
| 18 Dec · integrated | `pwsh -NoProfile -File scripts/verify-day2.ps1` | Exit 0. Compose startup through backend health 24.518 s, followed by 3/3 browser passes in 3.9 s. Earlier narrower run 24.110 s plus 3.4 s for the browser |

**Recorded environment** · Windows, 8 GB installed RAM, PowerShell 7.6.9, Temurin 21.0.13.1+2, Maven 3.9.16, Node 26.13.1, npm 11.20.0, Docker Engine 29.10.2, Compose 5.8.1, Linux amd64 containers and Chrome 158.0.8127.108. These are observations from the run. This review did not re-query the host.

The integrated timer starts after image build, includes migration and restart, and stops after the overall backend health request. It excludes browser checks. The record reports zero initial public tables, one migration applied, validation, a non-superuser migration login, rejected invalid metadata, the same cluster identity after restart and zero migrations reapplied. It also records one backend listener at `127.0.0.1:8080`, an idle worker without mounts or ports, and exit 2 for an unexpected argument. These findings agree with the assertions in the script. No retained per-step transcript independently establishes the runtime state.

### 10.2 Local results directly inspected

The latest ignored reports are replaceable. The table identifies their exact bytes without copying environment properties. Filenames use `TEST-local.airedteam.<suite>.xml` under `backend/target/surefire-reports/` for the first two rows and `backend/target/failsafe-reports/` for the third.

| Suite | Passed / total | Failures / errors / skipped | Suite time | XML SHA-256 |
|---|---:|---|---:|---|
| BuildBaselineTest | 3/3 | 0 / 0 / 0 | 0.091 s | `8e9393c0a13240fdfaa6f4caf5715ac9032a69eef7c02cbc16afc0298ce9b6d7` |
| ContractTest | 1/1 | 0 / 0 / 0 | 0.294 s | `2c15e7e55d1eb0d56e8b36ef649f45bcc576237a39df8209ebf5ef1c5380c3f5` |
| BackendHealthIT | 3/3 | 0 / 0 / 0 | 3.496 s | `ec549ca3175e8034ebc749b14c294b8c80df7c4c4ff6ae79909fe09f2adee4da` |

- Local report modification times were 21:36:53–21:36:58 IST on 18 December. Failsafe records three completed, zero flakes and no timeout. The integration XML contains `BOOT_MS=1863`, consistent with the offline build. No Git revision is established by these XML results.
- `frontend/test-results/.last-run.json` at 21:37:36 IST says `passed` with an empty failed-test list. The file contains no case count, timings or source revision. The three-case count comes from the engineering record and matches the suite definition.
- The packaged dependency list has 100 entries, Quarkus core 3.40.2.1 and no JUnit match. The runtime application JAR contains the guard and byte-identical copies of the generated HTML, JavaScript and CSS in `frontend/dist`. The migration JAR and compiled resources contain the source V1 SQL byte for byte. The worker JAR contains exactly one class, IdleWorker. These checks establish packaging consistency only.

| Inspected artifact | SHA-256 at review |
|---|---|
| `backend/runtime/target/quarkus-app/app/backend-runtime-0.1.0-SNAPSHOT.jar` (application portion only) | `49008ba6ee3611fb89fdb8da59688568e383e7d61349416c903b9182c0ad9766` |
| `backend/migration/target/migration-0.1.0-SNAPSHOT.jar` | `8302dcae28323a8beae419632af845c43d1a663d91df7c677a7ccd62101402c1` |
| `worker/target/worker.jar` | `185ed3275539a2ecc8338efaefc23a7d9490c6e74b8d22388091799cd5c78c26` |

The migration image copies compiled classes and dependencies directly. These JAR hashes do not identify a complete container or the full Quarkus distribution. File times show documentation updates after the tests. No contemporaneous signed or hashed source manifest was located.

### 10.3 Checks executed for this assessment

On W before adding this report, `python -B scripts/check_day1_docs.py` passed with 20 FR, 24 AT, eight supplemental gates, six families, 12 threats, 131 local links, 15 days, 100 hours and 32 NOT_RUN. `python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v` passed 14/14 in 1.024 s. `git diff --check` reported no tracked whitespace errors. It excludes untracked files. These checks do not verify service behavior.

With this report present, the same checker passed with 177 local links and unchanged application statuses. All 14 documentation tests passed again. A separate read-only check found 20 numbered sections, 20 requirement rows and all 32 distinct application IDs in the ledger. The 60-file fingerprint in §17 remained unchanged.

## 11. Tests without execution evidence

The [acceptance matrix](../test-matrix.md) has no execution rows or corresponding reviewed result files. §18 enumerates all 32 NOT_RUN checks. Further work without a verified result includes a clean checkout with empty caches, non-Windows wrapper execution, checksum rejection, full resolved dependency and license inventory, coverage, software bill of materials (SBOM), vulnerability, secret and image scans, runtime headroom under sustained load, migration upgrades and restore, full contract conformance, and use of a pinned browser binary across environments. No product rerun was attempted during this assessment.

## 12. Known bugs and unresolved issues

Priority expresses review urgency. No new runtime failure was reproduced or security severity assigned.

| Priority | Finding and evidence | Consequence |
|---|---|---|
| Before handoff | **Incomplete Git snapshot, verified.** The tree at HEAD lacks all integrated production modules. See §§6 and 17. | An independent checkout cannot reproduce the reported integrated run. The reviewed source must include untracked files. |
| Review now | **Health response validation mismatch, inferred.** `frontend/src/main.tsx` lines 13–27 checks a JSON-like content type, HTTP code and top-level status. `docs/api-contract.yaml` requires a checks array. `health.spec.ts` covers an unknown status and a substituted 503, with no required checks field in either response. | A 200 response with UP and a missing or malformed checks array can be shown as healthy. The live integration test checks that the array exists. It does not cover this client-side case. |
| Review now | **R01 and R02 remain partly open.** The personal-use decision, approved trusted downloads, 8 GB host exception and observed startup supersede earlier workstation concerns. Sustained headroom, distribution inventory and comprehensive license review remain unverified. | Available memory for additional concurrent services is unknown. Personal Docker use gives no general distribution approval. |
| Before depending on reproducibility | **R03, R04 and R13 evidence incomplete.** JUnit discovery and key pins are supported. Empty-cache portability, stronger wrapper archive provenance, full final dependency graph and scans remain outstanding. | The project cannot yet substantiate the entire supply chain or a clean installation claim. |

**Previously observed and corrected according to the record.** The empty backend JAR warning, early image tag lookup failure, premature lint run and Compose secret injection failure predate the successful integrated runs. The migrator now reads transient input on standard input. The Playwright console color warning had no recorded effect. The published Wrapper archive SHA-512 sidecar was unavailable. A matching published SHA-1 and locally computed SHA-256 leave stronger independent archive verification open. The Maven distribution itself has a separate pinned SHA-256.

## 13. Technical debt

1. **Build ordering.** `backend/runtime/pom.xml` copies an existing `frontend/dist`. The PowerShell build prepares it first. A standalone Maven invocation can omit or reuse stale assets. The harness health tests do not assert the packaged UI version.
2. **Portability and reproducibility.** Scripts depend on Windows commands, the local Desktop Linux named pipe, PowerShell, installed Chrome and port 8080. Offline verification presumes populated caches. The browser version is observed and can drift independently of Playwright.
3. **Test durability.** `BackendHealthIT` extracts the port from a framework log message. The script compares an exact worker inspection string and a single idle event. Future harmless output changes may break these checks. The last-run browser marker lacks case details.
4. **Architecture enforcement.** The root POM moved mandatory nonzero discovery into the harness. That protects its two suites, while new production modules can build without local tests. A worker class allowlist, `jdeps` and selected classpath markers cover only a subset of the ADR-001 import and ownership rules.
5. **Record drift.** [Risk register](../risks.md) R01–R04 and the ADR retain earlier planning assumptions. The dated limitations and progress records supersede several of them. Retain that chronology when documenting the eventual decision.

## 14. Security and architecture deviations

**Effective scope observed in source.** The worker has no work handler, network, credential mount or application data access in its declared configuration. The database declares one internal network with no published port. The verifier uses random session credentials, removes temporary environment entries after startup and launches the backend with a restricted environment. The browser tests restrict page requests to the local origin. These measures support a limited scaffold review. The [threat model](../threat-model.md) and ADR-003 require broader proof.

| Expectation | Assessment |
|---|---|
| ADR-002 preflight | `verify-day2.ps1` runs Compose configuration validation before startup. Explicit inspection of effective worker and DB membership occurs after startup and again after restart. No pre-start assertion of the resolved network policy was found. This is a sequencing gap against ADR-002 step 3. |
| SPEC §4 tooling | JUnit 5 is retained. Java HttpClient and Compose scripts supply the current integration checks. REST Assured and Testcontainers listed in SPEC are absent from these suites. No explicit permanent replacement decision was found. Plain JPA, OIDC and application REST tooling have no current business workload. |
| ADR-002 provenance and browser verification | The installed Chrome channel is used. Bundled browser revision and notices remain unverified. No complete current scanner output, database date, SBOM, plugin review or transitive license sign-off was located. Pre-install review compliance cannot be established from the record. |
| SPEC §§5.1 and 8 audit | V1 checks JSON object shape. It provides no content allowlist or append-only application grants. The negative insert uses the administrative SQL helper and catches a check violation. It cannot demonstrate application permissions, safe metadata or a tamper-resistant audit trail. |
| SPEC §8 and ADR-004 logs | The backend suppresses selected metadata and exception fields. The tests inspect two startup paths. Free-form messages have no general sanitizer demonstrated. Worker and migrator error paths use plain text. End-to-end redaction remains open. |
| ADR-003 isolation | Idle isolation cannot prove authorization, credential separation or denial during a real workload. No platform login, TLS session handling or independent policy verifier exists. D04 remains the mandatory gate for active work. |

The review found no implemented general-purpose dispatch path in the D02 artifacts. No scan or independent runtime security assessment was performed. Absence of an observed issue cannot establish freedom from vulnerabilities.

## 15. Placeholders, mocks and incomplete behavior

- **Intentional idle worker.** The latch is real, and the process is intentionally inert. It has no queue consumer, dispatch protocol or result producer.
- **Reserved API.** The YAML reserves a versioned namespace. The only documented operational endpoints are framework health routes. No business API is implied.
- **Process-only UI.** The live page displays a manual-refresh snapshot. Database connectivity, migrations and worker condition are checked separately by the script. The health reads do not query those components.
- **Substituted browser responses.** The invalid readiness response and DOWN liveness response are explicit Playwright substitutions. The first case and recovery read use the live backend. There is no evidence of a live 503 caused by a failing dependency.
- **Documentation doubles.** In-memory edits and synthetic evidence files in the Python suite exercise the checker. They do not populate the application acceptance register.

## 16. Dependencies affecting Day 3

[PLAN D03](../PLAN.md) line 21 depends on D02 and an owner inventory. SPEC §§6 and 11 and [R07](../risks.md) require a reviewed, synthetic-only fixture scope, stable policy and independent labels. The proposed fixture contract remains design-only. No separate approved inventory, frozen corpus, fixture revision or review receipt was located.

| Decision or evidence | Readiness |
|---|---|
| Human review and merge of the complete D02 candidate | Pending. Day 1 approval and the foundation-only CONDITIONAL GO do not cover W |
| Owner inventory and confirmation of the declared local fixture boundary | Pending. Proposed documentation alone cannot establish owner authorization |
| Capacity on the approved workstation | Startup recorded. Additional memory and disk headroom remain unknown |
| D03 exit evidence | Future work. Both profile self-tests, repeatable seed and reset state, independent observations, build hashes, private isolation and absence of platform dispatch remain unverified |
| Later identity, role and isolation decisions | R05, R06 and R08 remain open for subsequent gates. D03 does not confer permission to start active platform checks |

## 17. Git snapshot and revision identity

The first status observation was at **2026-12-18 21:41:39 IST**. Branch `codex/d02-backend-bootstrap` had no upstream shown. HEAD, local `main` and cached `origin/main` pointed to the same merge. No remote query was made.

| Reference | Full Git revision | Interpretation |
|---|---|---|
| D01 administrative checkpoint | `b7dbd22009cdfe40aa8f30d031cd5ab1ff9184fd` | Scope and documentation approval |
| README checkpoint | `139116329d47486c8a695ed1669a1475bc039a00` | Workstation readiness |
| Separate CLI | `f2c262c83d2ed89c6c1a7545d0c14c9732a0501b` | The earlier checkpoint's description of uncommitted files is historical |
| Foundation development base | `23b3c702ea2a2873d27407b6e0370b5dfe50d777` | Base cited by 17 December tests |
| Foundation commit on thiru | `f81c9a04e924c5cf173e8e3b692ff1304324f83e` | Java 21 and JUnit 5 foundation |
| HEAD and integrated development base | `cf9bc04fb45d4b6b262b638e827cc3b1c358fa9c` | Merge of foundation into main. Same tree as the preceding row, `61588b9aa6c055929ce66743a878153edae92098` |

**Snapshot W** is the working tree before this report. It contains 32 tracked and 28 non-ignored untracked files. The index matches HEAD. The tracked delta is eight files, 140 insertions, 15 deletions. There are 36 affected paths in total before this report and 37 including it. The report itself is the 29th untracked path. No staging, commit, branch change or merge was performed.

**Inspection fingerprint** · SHA-256 `7d5da3b9161b4c9e862fa28b50fb124e64277f51a9a7dbb506253b825695de95` over 60 files. Reproduce by reading `git ls-files --cached --others --exclude-standard -z` at the repository root, excluding only this report, sorting the UTF-8 decoded forward-slash paths by Unicode code point, and concatenating one UTF-8 line per file. Each line contains lowercase SHA-256 of the raw working file bytes, two spaces, the relative path and LF. Hash those concatenated bytes with SHA-256. Line-ending changes affect the digest. It identifies inspected content, excludes ignored outputs and cannot retrospectively identify the exact test revision.

Read-only Git checks included `git --no-optional-locks status --porcelain=v2 --branch --untracked-files=all`, `git log -6 --format='%H %T'`, `git diff --stat`, `git diff --cached --stat`, `git diff --name-status 23b3c70..HEAD`, `git diff --stat f81c9a0 HEAD` and `git ls-tree -r --name-only HEAD -- backend worker frontend scripts infra`.

## 18. Acceptance criteria and verdicts

**PASS** means the specified narrow criterion is supported by the cited evidence. **FAIL** means an observed condition contradicts it. **PARTIAL** means material evidence exists with a significant gap. **NOT_RUN** means no qualifying execution or review result is available. PARTIAL is an assessment label only. The source matrix is unchanged.

### D02 local exit evidence

| PLAN D02 criterion | Verdict | Basis and scope |
|---|---|---|
| Repeated clean builds | PASS | Recorded online and cached offline clean verification, both exit 0. Same workstation |
| Nonzero baseline tests | PASS | Inspected 4 Surefire and 3 Failsafe results. Earlier empty-suite negatives recorded |
| Empty DB migration and restart | PASS | Recorded V1 applied once, same database identity, validation and zero reapplied |
| Health up | PASS | Retained packaged integration pass for all three health reads. Process only |
| UI loopback only | PASS | Bind guard, recorded single listener and browser run for the packaged configuration |
| Isolated idle worker | PASS | Inspected single-class JAR, recorded effective settings, idle event and argument rejection |
| Actual setup commands documented | PASS | README matches the build and verification script entry points |

The following are **separate review questions**, excluded from the seven local checks.

| Review criterion | Verdict | Reason |
|---|---|---|
| Can a clean checkout of current HEAD supply the integrated sources? | FAIL | Git tree inspection directly shows the missing modules and scripts. No clean build was attempted |
| Is the ADR-002 verification record complete? | PARTIAL | Pins and repeat builds supported. Provenance, inventory, preflight and portability gaps remain |
| Is final integrated human approval recorded? | NOT_RUN | No qualifying decision located. Human review and merge remain pending |

### Product acceptance ledger

All IDs within each grouped row have the listed individual verdict. The first planned AT dates follow the matrix. N gates span multiple tickets. **PASS 0 · FAIL 0 · PARTIAL 0 · NOT_RUN 32.** With zero executed product cases there is no product pass rate.

| Check IDs | Gate | What remains to be demonstrated | Verdict |
|---|---|---|---|
| AT-01, AT-02, AT-03, AT-04, AT-05, AT-06 | D06 | Public classification, protected denial, repeatability, semantic decision, mode separation and linked correction | NOT_RUN |
| AT-07, AT-08 | D07 | Paired M1 and M2 assertions | NOT_RUN |
| AT-09, AT-10 | D08 | Paired M3 and M4 conformance | NOT_RUN |
| AT-11, AT-12 | D09 | M5 final state and matched corrected results | NOT_RUN |
| AT-13, AT-14, AT-17 | D04 | Scope denial, independent network restrictions and resource authorization | NOT_RUN |
| AT-15, AT-19 | D11 | Untrusted input isolation and model fallback | NOT_RUN |
| AT-16, AT-20, AT-23 | D10 | Cross-sink redaction, safe exports and ambiguous evidence handling | NOT_RUN |
| AT-18, AT-22 | D13 | Cancellation and interruption recovery, matched comparison | NOT_RUN |
| AT-21 | D14 | Fresh installation, launch, reset and restored backup | NOT_RUN |
| AT-24 | D12 | Authorized end-to-end browser workflow | NOT_RUN |
| N-01 | Multiple | Controlled startup, dashboard p95 and demo timings | NOT_RUN |
| N-02 | Multiple | Capacity, deadlines, idempotency, cancellation and recovery | NOT_RUN |
| N-03 | Multiple | Authorization, network, browser and session boundaries | NOT_RUN |
| N-04 | Multiple | Integrity, retention, audit, deduplication and restore | NOT_RUN |
| N-05 | Multiple | Per-module coverage, boundaries, negative tests, scans, SBOM and review | NOT_RUN |
| N-06 | Multiple | Model privacy, reliability, valid references, usage and cache limits | NOT_RUN |
| N-07 | Multiple | Inventory, accessibility, report completeness and safe presentation | NOT_RUN |
| N-08 | Multiple | Revision-linked trace, handover, submission and release approval | NOT_RUN |

## 19. Estimated completion

**Local D02 engineering evidence is 7/7 (100%)** under the seven explicit PLAN exit observations. The separate review and Git handoff remain open. **Fully accepted MVP requirements are 0/20 (0%).**

For a working implementation estimate, give each P0 requirement equal weight. Award 0 for design or preparatory documentation alone, 0.25 for a concrete prerequisite, 0.50 for an exercised subset of the required behavior, 0.75 for a substantially complete workflow awaiting final evidence and 1 for accepted behavior. The scoring is a reviewer judgment, independent of the PLAN's hour estimates.

| Credit | Requirements | Contribution |
|---|---|---:|
| 0.50 each | FR-16, FR-19 | 1.00 |
| 0.25 each | FR-15, FR-18 | 0.50 |
| 0 | Remaining 16, including FR-20 | 0.00 |

**1.50 / 20 = 7.5% estimated MVP implementation.** FR-15 earns credit for configured confinement and FR-18 for artifact separation. FR-19 earns credit for an exercised traceability mechanism. The estimate does not award a reporting workflow for a health page or count separate CLI behavior. Different weighting of the larger future workflows would change this number.

## 20. Recommendations before proceeding

1. **Keep D02 in review.** Give the human reviewer the complete §6 inventory, including all 28 untracked paths and the lockfile. Reconcile it to the intended candidate and keep generated outputs, raw test XML and transient credentials outside Git. Capture the reviewed revision and decision before relying on a clean checkout.
2. **Resolve or explicitly disposition the health contract mismatch and ADR gaps.** Review the handling of malformed health responses, network policy preflight, test-tool choices, outstanding dependency review and the limits of the workstation measurements. Record which items remain deferred with the applicable owner and gate.
3. **Bind the evidence to the reviewed revision.** At the next authorized verification, retain sanitized per-suite outcomes, actual build identity, environment and timings for the candidate. Distinguish warm-cache reproducibility from a fresh installation. Preserve the 32 NOT_RUN entries until their own evidence requirements are met.
4. **Confirm D03 prerequisites separately.** Obtain the owner's reviewed synthetic inventory and fixture boundaries, confirm adequate local capacity and wait for explicit D03 initiation after the prior gate. Keep D03 confined to the planned fixture scope. Maintain the D04 denial gate and leave model use disabled.

This report is an assessment of the local candidate. It records no implementation approval, scope expansion, release decision or D03 work.
