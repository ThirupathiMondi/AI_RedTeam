# Observations and open gates

## Day 2 corrections · 22 December 2026

The [resolution report](reports/day-02-defect-resolution.md) supersedes the defect status below. The integrated revision `95485da21e585ce360af7dfd3644748d6eff11d3` passed two offline builds and disposable integration. The owner approved the Day 2 candidate for a branch push and explicitly excluded merging. The separate inventory approval grants no execution authority.

The resolved Compose policy is tied to the reviewed 5.8.1 model. Review unexpected defaults before updating it. The worker remains idle. The backend reports process health only. Maven packaging checks file presence and the full test lifecycle verifies freshness. V2 will reject existing whitespace-only labels. A populated historical upgrade was not exercised. Cleanup is best effort on host or engine failure. Test image tags may remain. Fresh installation, complete supply-chain and license review, sustained capacity, application audit roles, active isolation and all 32 product checks remain open.

## Day 2 independent investigation

22 December 2026 · The [QA report](reports/day-02-defect-investigation.md) records two offline builds, live private PostgreSQL restart and persistence checks, loopback browser checks and negative diagnostics. The verifier needs a pre-start isolation policy check. Malformed health responses, missing UI packaging, exceptional cleanup, contract-test sensitivity and whitespace-only audit labels need correction. The investigation also found retained project image tags. The reviewed files still lack an integrated commit, final human disposition and approved fixture inventory. No production sources, acceptance verdicts or scope changed.

## Day 2 integrated verification

18 December 2026 · Local changes based on `cf9bc04`, pending review. Windows, 8 GB installed RAM, PowerShell 7.6.9, Temurin 21.0.13.1+2, Maven 3.9.16, Node 26.13.1, npm 11.20.0, Docker Engine 29.10.2, Compose 5.8.1, Linux amd64. These results supersede the earlier partial Day 2 counts.

| Command from repository root | Observed result |
|---|---|
| `pwsh -NoProfile -File scripts/build-day2.ps1` | Exit 0. Locked install, lint, type check and production UI build passed. Maven clean verification took 25.806 s with 4 unit and 3 integration tests passing. Packaged backend through all three responses took 2.302 s |
| `pwsh -NoProfile -File scripts/build-day2.ps1 -Offline` | Exit 0 with populated caches. Same frontend checks, 7/7 Java tests passed, Maven 23.348 s and backend through health responses 1.863 s. Both builds verified that the worker JAR contains only IdleWorker and depends on java.base |
| `pwsh -NoProfile -File scripts/verify-day2.ps1` | Exit 0. A fresh project reached backend health in 24.518 s including database creation, migration and restart, after image build. Three Playwright tests passed in 3.9 s. An earlier run before the additional negative checks also passed in 24.110 s plus 3.4 s for browser tests |

**Database.** On the private Compose network, the public schema initially contained zero tables. PostgreSQL 17.12, pgJDBC 42.7.14 and Flyway 12.0.0 applied and validated [V1](../backend/migration/src/main/resources/db/migration/V1__audit_event.sql) with a non-superuser role. Invalid audit metadata was rejected. The database identity survived restart, the V1 checksum validated again and zero migrations reapplied. The disposable session removes only its own containers and volume. This verifies the initial schema and restart, not backup or recovery.

**Isolation and UI.** The database had one internal network and zero published ports. The non-root worker stayed idle with a read-only root, no network, no mounts, no published ports and all capabilities dropped. Unexpected arguments produced exit 2. No dispatch exists. Windows reported one listener for the packaged process on 127.0.0.1:8080. Playwright 1.66.0 used installed Chrome 158.0.8127.108. The live page showed all three health results and passed keyboard focus and narrow viewport checks. The invalid-response and HTTP 503 cases used explicit browser response substitutions, and refresh recovered against the live backend. The page makes no claim about database or worker status.

**Build inputs.** The [Compose configuration](../infra/compose.yaml) pins the PostgreSQL Linux amd64 manifest and the [Dockerfile](../infra/Dockerfile) pins Temurin 21.0.13.1+2 for the two Java images. The [npm lock](../frontend/package-lock.json) contains 169 registry entries with integrity fields. This Windows install selected 143 packages. The [OpenAPI skeleton](api-contract.yaml) reserves /api/v1 and documents the three existing health routes. The contract test checks the local structure and references only.

**Issues observed.** The first Temurin tag lookup failed, then the official exact patch tag and platform digest were verified. An early lint invocation preceded creation of the browser test directory and failed. Both final lint runs passed. Compose rejected an environment-backed secret on the read-only migration service. The corrected one-shot migrator reads the per-session password from standard input and retains the read-only filesystem. A Playwright console color warning had no effect on the results.

**Scope.** Quarkus serves the built UI and API directly on Windows. Compose runs PostgreSQL, the transient migration job and the idle worker. There is no runtime database-backed business API in D02. No fixtures, active checks or external model calls ran. The timings are local smoke observations with cached dependencies, not full N-01 or D04 evidence. Remaining limitations include full dependency and license review, scanning, SBOM, fresh-machine reproducibility, non-Windows verification, sustained resource use, broader coverage and later isolation tests. No release approval is implied.

## Day 2 backend bootstrap

18 December 2026 · Windows, Temurin 21.0.13.1+2, Maven 3.9.16, working tree based on `cf9bc04`. The [runtime](../backend/runtime/pom.xml) uses the Quarkus 3.40.2.1 BOM and matching Maven plugin. The [JUnit 5 harness](../backend/pom.xml) depends on the runtime POM for build order only. It excludes transitive runtime dependencies and starts the packaged JAR in a child JVM. The original three baseline tests are unchanged. Both Surefire and Failsafe 3.5.4 require nonzero test discovery in the harness. The runtime module packages the service and has no in-process test suite.

| Command from the repository root | Observed result |
|---|---|
| `.\mvnw.cmd -B -ntp -C "-Dquarkus.analytics.disabled=true" clean package` | First package succeeded with three baseline tests |
| `.\mvnw.cmd -B -ntp -C "-Dquarkus.analytics.disabled=true" clean verify` | Initial online verification passed three baseline and two integration tests. A separate classpath test was then added |
| `.\mvnw.cmd -o -B -ntp -C "-Dquarkus.analytics.disabled=true" org.apache.maven.plugins:maven-dependency-plugin:3.9.0:tree` | Vert.x HTTP, SmallRye Health and JSON logging extensions at 3.40.2.1. Harness uses Jupiter 5.14.4, Platform 1.14.4 and test-only Jackson Databind 2.21.8. No JUnit 6 in the resolved project trees |
| `.\mvnw.cmd -o -B -ntp -C "-Dquarkus.analytics.disabled=true" clean verify` | Three baseline and three integration tests passed. Build analytics are now disabled in `.mvn/jvm.config` |
| `.\mvnw.cmd -o -B -ntp -C "-Dsurefire.excludes=**/*Test.java" test` | Expected exit 1 from Surefire, “No tests were executed!” |
| `.\mvnw.cmd -o -B -ntp -C "-Dfailsafe.excludes=**/*IT.java" verify` | Expected exit 1 from Failsafe, “No tests were executed!” |
| `.\mvnw.cmd -o -B -ntp -C clean verify` (twice) | Both passed 6/6 with no failures, errors or skips. Maven times were 21.851 s and 20.452 s. Child launch through all three responses took 2.282 s and 2.191 s respectively |
| `java -jar backend/runtime/target/quarkus-app/quarkus-run.jar` | Separate default-port check with a minimal environment. Windows reported one TCP listener for the process at `127.0.0.1:8080`. All three routes returned HTTP 200 and JSON status `UP`. The child stopped and released the port |

**Evidence scope.** [BackendHealthIT](../backend/src/test/java/local/airedteam/BackendHealthIT.java) uses an ephemeral loopback port, checks the combined, live and ready responses and rejects an override to `127.0.0.2` before listening. It parses JSON console records on both paths, checks required fields and rejects selected metadata, exception fields and a synthetic configuration marker. This does not prove redaction for future application messages. Health reflects the current process only. No database, containers, worker, fixtures or external services participated.

**Remaining gaps.** The packaged dependency list had 100 entries and no JUnit match. Local POM and parent license metadata were inspected. Full plugin and transitive review, scanning, SBOM, fresh-cache and non-Windows runs, wrapper provenance, coverage, full-stack startup and resource headroom remain open. No distribution approval or application acceptance is inferred. AT-01–24 and N-01–08 remain NOT_RUN.

## Day 2 Java build baseline

17 December 2026 · Windows, Temurin 21.0.13.1+2, working tree based on `23b3c70`. Only the parent and test-only backend module participated. No production code, services or containers ran.

| Command from repository root | Observed result |
|---|---|
| `.\mvnw.cmd -v` | Maven 3.9.16, Java 21.0.13.1 |
| `.\mvnw.cmd -B -ntp -C clean verify` | Initial build passed 3/3. Maven warned about an empty JAR. The backend now skips empty packaging |
| `.\mvnw.cmd -B -ntp -C org.apache.maven.plugins:maven-dependency-plugin:3.9.0:tree` | Test scope only. Jupiter aggregate, API, params and engine 5.14.4, Platform commons and engine 1.14.4, OpenTest4J 1.3.0 and API Guardian 1.1.2 |
| `.\mvnw.cmd -o -B -ntp "-Dsurefire.excludes=**/*Test.java" clean test` | Expected exit 1. Surefire 3.5.4 rejected empty discovery with “No tests were executed!” |
| `.\mvnw.cmd -o -B -ntp "-Dmaven.compiler.release=17" clean test` | Expected exit 1. One test rejected class file major 61 instead of 65 on JDK 21 |
| `.\mvnw.cmd -o -B -ntp -C clean verify` | Three successful runs with the final build configuration, including the rerun after the release mismatch. Each ran 3 tests with 0 failures, errors or skips. No empty JAR was produced |

**Provenance.** Maven Central’s SHA-512 matched the Maven 3.9.16 ZIP. Its SHA-256 is pinned in [wrapper properties](../.mvn/wrapper/maven-wrapper.properties). The Apache Wrapper 3.3.4 `only-script` archive had no SHA-512 sidecar (HTTP 404). Its published SHA-1 matched. The locally computed archive SHA-256 was `6cb584c2bc907b849a0b931d8266d3ff3214cdd3127115ed4f49fb7176413d36`. The two scripts retain their Apache license headers. JUnit and Platform POMs declare EPL-2.0, OpenTest4J and API Guardian declare Apache-2.0.

**Limits.** These runs used the Windows wrapper. The standalone tests do not establish Quarkus integration compatibility, service startup, runtime headroom, application coverage or full dependency and plugin license or vulnerability review. No distribution approval is implied. AT-01–24 and N-01–08 remain NOT_RUN.

**P02 review · CONDITIONAL GO.** The developer approved this build foundation and accepted the documented limitations. D02 remains IN_PROGRESS. Outstanding checks include a fresh checkout with an empty cache, non-Windows wrapper execution, independent verification of the wrapper archive against a stronger published digest or signature, and SBOM generation. The build enforces Java 21, while the Temurin vendor and patch were observed locally. The classpath test checks one Quarkus marker. Broader module isolation and the remaining D02 deliverables still need verification.

## Day 1 observations

**17 December 2026 · Personal project owner decisions (R01–R02).** These decisions update the earlier host, download and Docker eligibility notes below. The owner signed off on Day 1 scope, architecture and the local documentation checkpoint at 22:54 IST. Day 2 remains unstarted.

- **Host.** The owner accepts the existing MSI workstation with 8 GB of installed RAM for this personal project. SPEC §1.2 used 16 GB as a planning assumption. Runtime headroom remains unmeasured.
- **Dependencies.** The owner permits downloads of required dependencies from official or trusted upstream sources for authorized work. This permission neither directs a download now nor authorizes sending project data.
- **Docker Desktop.** The owner confirmed personal, local use. The prior review of [Docker’s Desktop license terms](https://docs.docker.com/subscription-billing/desktop-license/) found that no paid subscription is needed for this use under the agreement. This decision does not cover redistribution or approve dependency licenses.

**Working rule for this review.** Use only synthetic, non-confidential evidence. Exclude credentials, secrets, real customer or employer data and unnecessary personal identifiers from logs and external chats. This precaution does not establish formal data-policy approval.

**17 December 2026 · 22:45:25 IST · R01 Docker connectivity.** The read-only query `docker version --format '{{.Server.Version}}'` passed (exit 0) on an approved retry after the sandbox denied pipe access. Docker Server reported 29.10.2 and `docker compose version --short` reported 5.8.1. No workloads were started. This confirms local engine connectivity at that time only. Docker entitlement, runtime validation and resource headroom remain open.

**16 December 2026 · Day 1 infrastructure follow-up · Windows restart required**

The [risk register](risks.md) assigns ownership and closure evidence. The [stack ADR](adr/ADR-002.md) distinguishes published versions from local tools.

## Windows workstation update · 16 December 2026

This machine-specific check supersedes the earlier missing-tool observations. The project remained at Day 1. No application, fixture or container workload was started.

| Item | Verified result |
|---|---|
| WSL | `wsl --install --no-distribution` exited 0. `wsl --version` reported 3.0.5.0. `wsl --status` showed default version 2 and reported that WSL 2 could not yet start. Windows Setup event 13 explicitly requires a reboot to finish enabling Virtual Machine Platform. No Ubuntu distribution was added |
| Docker | Owner indicated free Desktop eligibility. The first per-user attempt stopped with exit 6 while Virtual Machine Platform was being enabled. After WSL setup the retry exited 0. Desktop 4.103.0.249122 is installed per user with the WSL 2 backend. `docker --version` reported client 29.10.2 and `docker compose version` reported 5.8.1. The local Linux engine pipe check returned exit 1. Server version and container operation remain unverified |
| Java | Temurin MSI exited 0. Machine JAVA_HOME and PATH now select Eclipse Temurin 21.0.13.1+2. `java --version` and `javac --version` confirmed the runtime and compiler using the saved Windows environment. Oracle JDK 21.0.12 remains installed |
| Node and npm | Node 26.13.1 already bundled npm 11.20.0. A user-level copy took precedence. After updating that copy, `npm --version`, `npm.cmd --version` and `npx.cmd --version` returned 11.20.0 |
| Installer checks | Docker and Temurin installer SHA-256 digests matched the official Docker and Adoptium values and both Windows publisher signatures were valid. No Windows restart or license acceptance was performed on the owner's behalf |

**Remaining checks.** Save work and restart Windows. Open Docker Desktop, review the first-launch agreement and wait for the engine to start. In a newly opened PowerShell session run `wsl --status`, `docker version` and `docker info`. Confirm that WSL 2 can start and Docker returns server details. The workstation has 8 GiB installed RAM and about 12.1 GiB free disk after setup. Resource headroom under load remains unknown. This installation does not close the application, isolation or release gates.

## Day 1 follow-up · 15 December 2026

**Technical baseline verified locally. Human review and environment approval pending.** The [status report](reports/day-1-implementation-status.md) and original log below describe the earlier working tree. The later local commits on `codex/day-01-closeout` supersede their Git and checker findings. Nothing was pushed or merged. D02 has not started.

| Review finding | Action and observed evidence |
|---|---|
| Missing Git inputs | `e2bb9ce2cfbba506cb4f57649e7a27571742abf2` preserved the 17 previously untracked documents and utility, including the original report. The source instructions and specification remain unchanged |
| Unsupported outcomes and missing trace links | `9bedc2015be9270df75a9ce26d4c74197fe5cd97` added per-row minimums, supplemental AT and release-key validation, and [evidence checks](test-matrix.md#execution-evidence) for PASS and FAIL. A digest and reachable commit allow integrity checks. Human review still determines whether the observation supports the outcome |
| Release checklist and file hygiene | D15 now includes N-08. The extra README heading was removed. Both supplied instruction copies remain byte-checked. LF checkout rules and ignore patterns protect reproducibility and reduce accidental staging. `git check-ignore -v` matched local secrets, builds, raw evidence and backups. Reviewed reports, migrations and lockfiles remain available to Git |
| Regression proof | On the same current planning inputs, running the new tests against the checker from `e2bb9ce` produced eight failures, including all three reported false acceptances. The corrected checker passed all 14 tests. These include the five prior negative cases and checks for mismatched verdicts, missing artifacts, altered digests, wrong case IDs and unavailable revisions |
| Independent checkout | A sandboxed local clone initially returned Git exit 128. The approved local-only retry of `git clone --no-local --single-branch --branch codex/day-01-closeout <local-project> <temporary-checkout>` at `9bedc20` succeeded. All 21 files were byte-identical. `git status --porcelain -uall` was empty before and after testing. `git diff --check d6b2a96..HEAD` returned no diagnostics |
| Verified commands in that clone | Python 3.9.10, `python -B scripts/check_day1_docs.py` returned 0 with 20 FR, 24 AT, 8 supplemental gates, 6 families, 12 threats, 81 local links and 100 hours. `python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v` returned 0 with 14/14 passing. Link counts change when documentation gains references |
| Product evidence | All 32 product checks remain NOT_RUN. No package acquisition, service installation, build, fixture execution or runtime model call was performed. FR-19 remains partial pending an actual release trail |

### Owner decisions

| When | Decision and recommended disposition | Pending evidence |
|---|---|---|
| Day 1 review | Review this branch and confirm the existing synthetic, registered-local-fixture scope and architecture. Keep dispatch disabled until D04 denials pass | Owner review and merge decision. No target approval or permission to begin D02 is implied |
| Before D02 tooling · R01/R02/R04 | Confirm an approved host and permitted package sources, source/data handling, Docker entitlement and the JDK/npm alignment in [ADR-002](adr/ADR-002.md). Prefer an approved host with more memory if available | Host decision, licensing and policy confirmation. No installation or license acceptance has been made |
| Before D02 test setup · R03 | Prefer the documented JUnit 5 core and BOM-managed JUnit 6 integration split if the owner approves the exception to SPEC §4. Otherwise keep JUnit 5 in a separate harness against the packaged service | Record the chosen option before adding test dependencies. Prove discovery during D02 |
| By D03/D04 · R05–R08 | Owner to attest the inventory, isolated provider and catalog. Keep reviewer read-only by default. Approve a separate finding-review grant only if required. Never grant it dispatch | Approved fixtures, signed permission matrix and real network denial evidence |
| Before D11 · R09 | Keep runtime AI disabled with zero calls and spend until an approved model, license, data policy and budget exist | Provider approval and measured runtime evidence. This does not block documentation review |

Record any decision with its date, approver and scope. No approval was inferred. See the [risk register](risks.md) for the remaining downstream gates.

### Current preflight

Read-only Windows CIM checks found firmware virtualization enabled and a hypervisor present. The CPU query returned false for the SLAT and VM-monitor flags. These observations do not establish a usable container environment. Windows reported 12 logical processors, 7.36 GiB usable RAM, about 0.78 GiB free at sampling and about 19.4 GiB free on C:. The 16 GB figure remains a planning assumption.

`wsl --status` returned 50 and reported WSL absent. Docker Desktop was absent at the usual path. `Get-Command` found no Docker, Compose standalone CLI, Podman, Maven, Ollama or LMS on PATH. Java and javac reported 21.0.12, Node 26.13.1 and npm 9.8.1. The local JDK and npm differ from the proposed pins. No container, identity or model workload has been measured.

## Original Day 1 log · historical snapshot

### Repository and environment

| Command or check | Actual result |
|---|---|
| `Get-ChildItem -Force -Recurse` and `Get-Content -Raw -Encoding UTF8` on both supplied files | Initial tree contained only docs/AGENTS.md and docs/SPEC.md. Both read completely before changes. No original build, tests, plan or root instructions |
| `git status --short --branch` before initialization | Failed because Git discovered an unrelated drive-root repository with dubious ownership. No global trust exception added |
| `git init --initial-branch=main .` and `git switch -c codex/day-01-architecture` | Sandbox initially denied Git metadata writes. Approved retries created the local repository and branch. Later inspection showed a separate first README commit and branch changes during the session. No history rewrite or remote operation performed by this task |
| `Get-CimInstance Win32_ComputerSystem` and `Get-CimInstance Win32_OperatingSystem` | Sandbox CIM access initially denied, approved retry returned Windows 11 Home Single Language, 12 logical processors, 7,908,102,144 bytes usable physical RAM (7.36 GiB), about 1.39 GiB free at measurement |
| `[System.IO.DriveInfo]::new('C').AvailableFreeSpace` | 20,822,441,984 bytes, about 19.4 GiB free at measurement. Image and model fit unverified |
| `git --version`, `java --version`, `javac --version`, `node --version`, `npm.cmd --version`, `python --version` | Git 2.41.0.windows.1, Oracle Java and javac 21.0.12, Node 26.13.1, npm 9.8.1, Python 3.9.10. Java distribution and npm differ from proposed pins |
| `wsl --status` and `Get-Command docker,mvn,ollama,lms,podman` | WSL reports it is not installed. No listed executable on PATH. Docker Desktop absent at standard path. No project wrapper, approved provider, model budget or confirmed local inference capability. No inference calls made |
| `Invoke-RestMethod` against public Maven Central POMs, npm manifests and Adoptium release metadata | Sandbox DNS initially failed. Approved read-only queries returned the BOM and package constraints in ADR-002. Official release and license pages reviewed. No dependency installation, executable downloads or project data transfer to registries |

### Validation

The documentation checker reads the specification and planning tables. It does not build, exercise or certify the product. Release evidence and actual test status belong in the [acceptance matrix](test-matrix.md).

| Day 1 check | Observed result |
|---|---|
| `python scripts/check_day1_docs.py` | PASS for structural consistency. 20 FR, 24 AT, 8 supplemental gates, 6 families, 12 threats and 42 local links. 15 days, 100 hours, sprint totals 34/27/21/18. All 32 product checks recorded NOT_RUN |
| In-memory negative checks via Python `runpy` and `unittest.mock` | PASS for five rejected document changes. Wrong daily hours, missing AT, duplicate FR, unknown threat-test reference and broken local link. No files modified by these checks |
| `Get-FileHash AGENTS.md,docs/AGENTS.md,docs/SPEC.md` | PASS. Root copy matches supplied instructions. Original SHA-256 values unchanged. Instructions `DF41ED72292BD7E3729F69514E4B3301C994252B5CC8E48F50CB325479A1C3E5` and specification `658062721A0047D571BA95C233CDF336D5F566357F191B01FC43F669A34E0C7C` |
| Markdown table column count and local document review | No inconsistent table widths. Source-to-ticket review identified the JUnit and reviewer-role decisions in R03 and R06. Metadata review ruled out TypeScript 7 for the selected linter |
| `git status --short --branch -uall` and `git diff --check` | Branch changed to `thiru` with README commit `d6b2a96`. Tracked diff check returned no errors and excludes untracked files. Other Day 1 files and both supplied documents remain untracked at inspection. Clean reviewed baseline gate OPEN |
| Application build, AT-01–24, N-01–08, scans and runtime compatibility | NOT_RUN. No application or build manifests yet. The documentation checks above do not satisfy these gates |

### Before Day 2 at the original review

1. Developer reviews D01, confirms the original local-only scope, resolves the working branch and baseline with the human reviewer, and explicitly initiates D02.
2. Environment owner confirms a suitable local host, resources, WSL2/virtualization, Docker entitlement, approved source and registry rules and private network capability. Verify host requirements before any installation.
3. Agree on the JUnit split or independent harness, Java and npm alignment, license review and checksum strategy. D02 owns the wrapper, dependency locking, startup proof, initial migration, baseline tests and setup instructions.
4. Keep active execution disabled until the D04 isolation gate. Obtain reviewed fixture inventory by D03 and role decisions by D04. Provider choice, budget and data sharing remain pending for D11. The default is disabled with zero spend.

No application features, OpenAPI implementation, deployable fixture, migrations, lockfiles, real security findings, model integration, benchmark, SBOM, recovery exercise or submission artifacts exist from Day 1. All application builds, security checks, licenses for the complete resolved graph and runtime tests remain unverified. No release approval.
