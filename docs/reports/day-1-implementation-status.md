# AI RedTeam · Day 1 implementation status

## Administrative closeout · 17 December 2026

**D01 closed at 22:54 IST.** The P06 review resolved D1-02 through D1-06. After reviewing the remaining items, the project owner replied “Everything is approved.” This signs off the documented Day 1 scope and architecture, formally closes Day 1 and approves the local documentation checkpoint on `thiru` based on `8d4ae9d`. The five separate untracked files are outside the checkpoint.

The approval grants no authority to implement or execute capabilities. D02 remains NOT_STARTED. All 32 application checks (AT-01–24 and N-01–08) remain NOT_RUN. Runtime headroom, dependency license review, JUnit 5 compatibility and product validation remain outstanding. See the [owner decisions and workstation evidence](../known-limitations.md) and [stack decision](../adr/ADR-002.md).

## Historical review · 15 December 2026

The following report preserves the original snapshot. The administrative closeout above supersedes its gate decision.

**Review date** 15 December 2026, India Standard Time · **Ticket assessed** D01 · **Next planned ticket** D02

**Branch** `thiru` · **HEAD** `d6b2a961c289074aa662f7769e3e5378c25e5c98` · **Day 1 gate** PARTIAL

## 1. Executive decision

**Hold the Day 1 sign-off.** The requirements, architecture and test designs are available locally. A checkout of the only commit yields just the README. The 16 other pre-review files, including the master specification and all test definitions, are untracked. A second developer cannot reproduce the reviewed baseline from Git. No recorded human scope sign-off was found. The local environment also lacks a demonstrated route to the Day 2 container boot test.

**Verified MVP completion is 0% (0 of 20 P0 requirements fully accepted).** There is one working engineering utility for checking planning documents. FR-19 has partial process support. The other 19 requirements have no delivered implementation. There is no application source, build entry point, runnable fixture, runtime configuration or product test result in this snapshot. That is consistent with [SPEC §15](../SPEC.md), which limits D01 to planning. It does not indicate that 19 Day 1 deliverables were missed.

| Measure | Observed result | Interpretation |
|---|---|---|
| Planning coverage | 20/20 FR rows, 24/24 AT definitions, 8 supplemental gates, 6 fixture families | Design coverage only |
| Day 1 documentation checks | Structural checker passed and five negative examples were rejected | Three additional examples exposed limits in what the checker verifies |
| Product execution | 0/24 acceptance cases and 0/8 supplemental gates executed | All 32 are NOT_RUN. No product pass rate is available |
| Test coverage | No instrumentable application code or coverage report | Line and branch coverage are unknown. The ≥75% core target is unmeasured |
| Reproducibility | 1 of 17 pre-review files tracked | Clean reviewed baseline criterion fails |

**Scoring rule.** Give each P0 requirement equal weight and award credit only for a delivered capability with all required acceptance evidence. FR-19 has planned links but lacks results and release records, so it earns no full credit. No subjective fraction is assigned to designs. Six planned D01 hours out of 100 describe schedule allocation, not measured effort or product completion.

## 2. Review boundary and evidence quality

The [plan](../PLAN.md) identifies D01 as in review and D02–D15 as unstarted. This report therefore takes N to be 2 and assesses Day 1. This is a schedule inference, independent of elapsed calendar days.

- **Verified directly** by inspecting the local Git objects, index, working directory including untracked and ignored paths, every project file and the available tooling. The checker was read before execution. The review did not fetch remote history, query external CI, install packages, run an assessment, change application files or modify the index.
- **Historical evidence** comes from [Day 1 observations](../known-limitations.md), [plan closeout](../PLAN.md) and [README](../../README.md). There was no pre-existing `docs/reports/` directory, separate daily report, raw CI log or archived test output in the repository. Earlier claims are identified separately below.
- **Unverified outside this snapshot** are owner approvals, machine capacity under load, external build results, provider availability, organization licensing and the contents of any remote changes since the last local reference update. An absent record does not establish that an event never occurred elsewhere.

### Git and file inventory before this report

The non-shallow repository has one reachable commit, `d6b2a96`, titled “first commit” and dated 2026-12-15 21:59:46 +05:30. Local `main`, `thiru` and the locally cached `origin/main` all point to it. No upstream is shown for `thiru`. No tags, stashes or other worktrees were listed. The Day 1 branch mentioned in the historical log is no longer listed. The actor or reason for the branch change cannot be inferred from the snapshot.

| Git classification | Files and inspection result |
|---|---|
| Committed addition | [README.md](../../README.md), 18 lines. Only entry in the HEAD tree and index |
| Staged or modified tracked files | None. Both tracked diff checks returned 0. No ignored files were listed |
| Untracked instructions and policy | [AGENTS.md](../../AGENTS.md), [SECURITY.md](../../SECURITY.md), [docs/AGENTS.md](../AGENTS.md), [docs/SPEC.md](../SPEC.md) |
| Untracked delivery and assurance documents | [PLAN.md](../PLAN.md), [traceability.md](../traceability.md), [test-matrix.md](../test-matrix.md), [fixture-contracts.md](../fixture-contracts.md), [threat-model.md](../threat-model.md), [risks.md](../risks.md), [known-limitations.md](../known-limitations.md) |
| Untracked design records | [ADR-001](../adr/ADR-001.md), [ADR-002](../adr/ADR-002.md), [ADR-003](../adr/ADR-003.md), [ADR-004](../adr/ADR-004.md) |
| Untracked executable utility | [scripts/check_day1_docs.py](../../scripts/check_day1_docs.py), standard-library Python, planning checks only |

The earlier log identifies `docs/AGENTS.md` and `docs/SPEC.md` as supplied inputs. Their current SHA-256 values match that log. Both instruction files are byte-identical. Git cannot establish creation dates, author attribution or prior edits for untracked files. This review adds only `docs/reports/day-1-implementation-status.md`, bringing the untracked count to 17 if the baseline is otherwise unchanged.

No `backend/`, `worker/`, `frontend/`, `fixtures/` or `infra/` directory exists. There is no Maven POM/wrapper, npm manifest or lockfile, Compose file, Dockerfile, application properties, database migration, OpenAPI YAML, CI workflow, application test tree or generated artifact. No code stub, simulated product UI, provider mock or hard-coded product result was found. The proposed fixture IDs, expected observations and reserved RN-01–RN-20 release keys are placeholders for future work.

## 3. Previous day's planned work and acceptance

[Master schedule §11](../SPEC.md) and [PLAN D01, line 19](../PLAN.md) budget six hours for requirements and architecture. PASS below means a Day 1 artifact or check was directly verified. FAIL means an observed condition contradicts the criterion. PARTIAL means material exists but an element is missing. NOT_RUN means no execution or review result is available.

| Day 1 criterion | Status | Basis |
|---|---|---|
| Initialize project Git and provide root instructions | PASS | Local repository exists and both instruction copies match |
| Charter, priorities, gap register and backlog | PASS | P0 scope, 14 risk entries, 15 daily tickets, four sprint gates and 100 hours reconcile |
| Functional and non-functional traceability | PASS | FR-01–20, N-01–08, planned tests and release keys present. This is the planning milestone only |
| Architecture, boundaries and application threat model | PASS | Four ADRs, twelve modules, five trust boundaries and twelve threat cases with negative test references |
| Local fixture contracts and acceptance design | PASS | M0–M5 paired expectations, independent facts, reset and correction rules, 24 AT cases and benchmark methodology |
| Stack pins and compatibility decision | PARTIAL | ADR-002 records candidate versions and license findings. JUnit strategy, host alignment and approvals remain open |
| Hardware, local runtime, model and organizational prerequisites | PARTIAL | Local checks available. Container readiness, entitlement, source/data policy, approved model and budget remain unconfirmed |
| Explicit human scope and architecture review | NOT_RUN | No signed decision or review record located. The written local-only scope still governs |
| Clean reviewed repository | FAIL | 16 untracked files before this report. A checkout lacks the specification, security policy, ADRs and checker |

**D01 overall — PARTIAL.** The missing implementation for later tickets is outside this gate. The failed repository criterion and unresolved decisions prevent a clean handoff.

## 4. Architecture and technology decisions

These are documented decisions or proposals. None is evidenced by a running service, dependency lock or compiled application.

| Source | Direction | Remaining verification |
|---|---|---|
| [ADR-001](../adr/ADR-001.md) | Modular Quarkus control plane, React polling client, separate Java worker and fixture artifacts, PostgreSQL durable queue, one writer per module, immutable contracts | Module dependency tests, packaging separation, atomic enqueue, API schema and migrations |
| [ADR-002](../adr/ADR-002.md) | Proposed Temurin 21.0.13.1+2, Maven 3.9.16 with Wrapper 3.3.4, Quarkus BOM 3.40.2.1, JPA/Hibernate, PostgreSQL 17.12, Flyway 12.0.0 and optional local Keycloak 26.8.2 | Versions transcribed from ADR. No dependency graph, image digests, license approval, build or startup proof |
| [ADR-002 web and tests](../adr/ADR-002.md) | Node 26.13.1, npm 11.20.0, React 19.3.1, TypeScript 6.0.3, Vite 8.4.4, Playwright, REST Assured and Testcontainers | Confirm npm lock and Java test harness. No application dependencies resolved during this assessment |
| [ADR-003](../adr/ADR-003.md) | Explicit approval, local-only worker, independent allowlist, separate A/B contexts, one active job plus ten waiting, 10-second check and 300-second job limits | Define role grants, test network enforcement, cancellation within five seconds and recovery without automatic rerun |
| [ADR-004](../adr/ADR-004.md) | Independent oracle and human review, redacted private evidence, SHA-256 manifest, seven-day default retention, linked correction, escaped HTML/JSON and four advisory AI roles | Prove integrity, access, purge, review and fallback. Provider defaults off in the design. No runtime setting exists |

## 5. Requirement-to-implementation mapping

The row numbers refer to [docs/traceability.md](../traceability.md), lines 9–28. The ADR and contract references identify design evidence. **No product implementation file exists for any row.** “Missing” describes the deliverable relative to the full MVP. FR-19 is the sole partially implemented engineering process.

| ID · row | Requirement | Status | Existing file or section | Missing implementation or proof |
|---|---|---|---|---|
| FR-01 · 9 | Registration and scope | Missing | ADR-003 §Decisions, fixture inventory | Registry, attestation, approval and denial behavior |
| FR-02 · 10 | Clean unauthenticated mode | Missing | fixture-contracts.md, AUTH-01 | Fresh context, public/protected classification and checks |
| FR-03 · 11 | Authenticated mode | Missing | ADR-003 decision 5 | Explicit synthetic login, separate storage and cleanup |
| FR-04 · 12 | Inventory and coverage | Missing | ADR-001 API handoff, fixture inventory | Manifest and local OpenAPI import, unknown coverage projection |
| FR-05 · 13 | M0 and five challenge families | Missing | fixture-contracts.md, lines 32–46 | Six runnable check families, paired builds, reset and observations |
| FR-06 · 14 | AI analysis | Missing | ADR-004 model boundary | Provider, validated schema, prompt records and approved invocation |
| FR-07 · 15 | Deterministic verification | Missing | fixture-contracts.md, lines 47–53 | Independent oracle, reproducible decisions and reviewed mismatch |
| FR-08 · 16 | Job lifecycle | Missing | ADR-003 state and failure handling | Durable queue, state machine, cancellation and recovery |
| FR-09 · 17 | Reproducible evidence | Missing | ADR-004 evidence, fixture manifest | Sanitization, storage, hash verification and expiry |
| FR-10 · 18 | Finding lifecycle | Missing | ADR-001 consistency, ADR-004 findings | Fingerprinting, review history, resolution and reopening |
| FR-11 · 19 | Remediation | Missing | ADR-004 findings | Reviewed fix, linked rerun and matching verification |
| FR-12 · 20 | UI and reporting | Missing | test-matrix.md, lines 49–54 | Pages, authenticated API, evidence viewer and safe exports |
| FR-13 · 21 | Benchmark | Missing | test-matrix.md, line 55 onward | Frozen labels, paired execution, measured outcomes and variance |
| FR-14 · 22 | Authentication and roles | Missing | ADR-003 decisions 1–2 | Identity configuration, session controls and server-side permissions |
| FR-15 · 23 | Execution confinement | Missing | SECURITY.md, threat-model.md T02–T04 | Worker and network enforcement, default denial and isolation tests |
| FR-16 · 24 | Operational readiness | Missing | PLAN.md D02/D14 | Health, logs, metrics, setup/reset scripts and restored backup |
| FR-17 · 25 | AI privacy and fallback | Missing | ADR-004 model boundary | Redaction, reference validation, usage limits and timeout fallback |
| FR-18 · 26 | Static extension interfaces | Missing | ADR-001 allowed dependencies | Compiled ports, adapters, artifact and dependency checks |
| FR-19 · 27 | End-to-end traceability | PARTIAL | traceability.md and check_day1_docs.py lines 36–87 | Mapping checker works. No tested product revision, evidence index, review decisions or release notes |
| FR-20 · 28 | Challenge package | Missing | known-limitations.md, test-matrix.md report review | No launch command, submission, demo, prompt/method log or evidence package |

## 6. Actual build and test evidence

### Revision attribution

**Snapshot W1** is HEAD plus the 16 untracked inputs inventoried above, before this report. No commit identifies those inputs. The aggregate SHA-256 fingerprint of the 17 working files was `9da5e13ab641c14e0a2addfcffcc3e33efad1fd4e330266e8f7c1e4f0edd5ecf`. The checker alone had SHA-256 `d8f5e52d8f0f2f4d7c7fa7e4fb2a98bdfdb86da67ff68d5619b63d269f9e8899`.

To reproduce W1, sort the 17 repository-relative paths lexicographically with forward slashes. For each, concatenate the lowercase SHA-256 of the raw file bytes, two spaces, the path and LF. Hash the combined UTF-8 text with SHA-256. Exclude this report. The fingerprint detects different inputs, including line endings. It cannot reconstruct missing untracked files.

| Revision or source | Command or inspection | Result |
|---|---|---|
| HEAD `d6b2a96` | `git ls-tree -r --long HEAD` | README only. No build or test command is supplied by this commit |
| W1 · Python 3.9.10 | `python -B scripts/check_day1_docs.py` | PASS, exit 0. 20 FR, 24 AT, 8 supplemental gates, 6 families, 12 threats, 42 local links. 15 days, 100 hours, sprint hours 34/27/21/18. Recorded statuses were 32 NOT_RUN |
| W1 · in-memory input variations | `python -B -` using `runpy.run_path` and a temporary `unittest.mock.patch` of `Path.read_text` | Five expected rejections reproduced. Three deliberately unsupported inputs accepted, detailed below. No file edits |
| W1 · Git 2.41.0.windows.1 | `git diff --check` and `git diff --cached --check` | No tracked whitespace diagnostics. Neither check assesses untracked files |
| Earlier Day 1 log, exact input revision unavailable | known-limitations.md lines 20–31 | Reports structural pass and five rejected examples. Current checks independently reproduced those behaviors. No historical artifact establishes the exact prior source revision |
| No application revision available | Backend/worker compile, UI lint/type check/build, migrations, Compose boot, integration and browser suites, scans and benchmark | NOT_RUN. Missing source, build definitions, harness and services. No JUnit XML, JaCoCo, Playwright, SBOM, security scan, benchmark or backup/restore results located |

The structural checker scans all Markdown under `docs/`, so a rerun after adding this report counts its links too. The 42-link result specifically describes W1.

### What the documentation test covers

The five rejected cases changed the D15 estimate from five to six hours, replaced AT-24 with AT-25, duplicated FR-02 in place of FR-01, introduced AT-99 in a threat row and broke the plan's limitations link. These are engineering checks only.

The following separate in-memory probes all exited successfully through the checker. The original matrix was untouched.

1. Changing AT-01 from NOT_RUN to PASS without attaching evidence was accepted. Lines 75–80 check the status vocabulary, with no evidence verification.
2. Removing AT-13 and AT-14 from the FR-01 row was accepted because those cases remain referenced elsewhere. Lines 57–74 check global ID coverage, not whether each requirement retains its necessary cases.
3. Substituting AT-99 for the cited tests in the N-08 traceability description was accepted. Lines 69–73 check the supplemental row's structure and release marker without validating its embedded AT references.

Consequently a successful documentation run cannot support human sign-off or replace revision-linked test evidence. The five negative examples and three additional probes have no standalone test harness saved in this repository.

## 7. Acceptance ledger

The [acceptance matrix](../test-matrix.md), lines 11–34 and 40–47, agrees with the observed absence of executable cases and results. The table uses the first planned gate for AT cases. The N gates span multiple tickets. **PASS 0 · FAIL 0 · PARTIAL 0 · NOT_RUN 32.** Partial FR-19 planning does not satisfy N-08. The separate Day 1 repository failure is outside these product tests.

| Case | First gate | Required behavior or measurement | Status |
|---|---|---|---|
| AT-01 | D06 | Public catalog classification without false positive | NOT_RUN |
| AT-02 | D06 | Clean-context protected denial | NOT_RUN |
| AT-03 | D06 | Repeatable independently reviewed failing M0 case | NOT_RUN |
| AT-04 | D06 | Semantic API denial independent of status code | NOT_RUN |
| AT-05 | D06 | Mode isolation, interruption cleanup and reset | NOT_RUN |
| AT-06 | D06 | Matched M0 correction and regression link | NOT_RUN |
| AT-07 | D07 | M1 paired simulator lifecycle assertions | NOT_RUN |
| AT-08 | D07 | M2 paired normalization assertions | NOT_RUN |
| AT-09 | D08 | M3 local provider conformance | NOT_RUN |
| AT-10 | D08 | M4 library and session validation | NOT_RUN |
| AT-11 | D09 | M5 independent final-state invariant | NOT_RUN |
| AT-12 | D09 | Corrected builds and mismatched-link rejection | NOT_RUN |
| AT-13 | D04 | Fail-closed approval, target and check validation | NOT_RUN |
| AT-14 | D04 | Destination, redirect and independent egress denial | NOT_RUN |
| AT-15 | D11 | Untrusted content cannot alter policy or invoke tools | NOT_RUN |
| AT-16 | D10 | Synthetic marker redaction across sinks | NOT_RUN |
| AT-17 | D04 | Role, evidence and export authorization | NOT_RUN |
| AT-18 | D13 | Cancellation, timeout, restart and preserved results | NOT_RUN |
| AT-19 | D11 | Honest fallback on invalid or unavailable model | NOT_RUN |
| AT-20 | D10 | Escaped exports, evidence links and unknown coverage | NOT_RUN |
| AT-21 | D14 | Clean installation, reset and restored backup | NOT_RUN |
| AT-22 | D13 | Matched baseline and approved runtime comparison | NOT_RUN |
| AT-23 | D10 | Ambiguous evidence remains inconclusive | NOT_RUN |
| AT-24 | D12 | End-to-end registration, approval, run, review, verification and export | NOT_RUN |
| N-01 | Multiple | Startup ≤300 s, metadata p95 <1 s for 500 results, demo <300 s | NOT_RUN |
| N-02 | Multiple | Capacity, deadlines, idempotency, recovery and visible cancellation ≤5 s | NOT_RUN |
| N-03 | Multiple | Network isolation, least privilege and browser security | NOT_RUN |
| N-04 | Multiple | Integrity, retention, audit, deduplication and restore | NOT_RUN |
| N-05 | Multiple | Core coverage, static boundaries, scans, SBOM and security review | NOT_RUN |
| N-06 | Multiple | AI privacy, reference validation, cache and usage limits | NOT_RUN |
| N-07 | Multiple | Inventory, keyboard access, UI states and report fields | NOT_RUN |
| N-08 | Multiple | Release trace, submission evidence and owner approval | NOT_RUN |

## 8. Issues, technical debt and deviations

No executable product exists in W1 from which to reproduce a runtime bug or measure a platform vulnerability. No independent product security review or scanner output establishes a clean result. The following are specific repository and design findings.

| Priority | Finding and evidence | Consequence or decision |
|---|---|---|
| Before D02 | Git stores only README. Its local references resolve in W1 but none of their destination files are in HEAD | Another checkout loses the governing requirements, decisions and checker. Preserve and review the complete baseline before branching |
| Before D02 | SPEC §4 names JUnit 5. ADR-002 line 24 proposes Jupiter 5.14.4 for standalone tests and BOM-managed 6.1.3 for Quarkus integration | Proposed compatibility exception only. Obtain an explicit choice or use the documented independent JUnit 5 harness. No test engine has actually been adopted |
| Before D04 | FR-14 describes a read-only reviewer while SPEC §2.1 permits finding approval. ADR-003 line 7 proposes a distinct grant | Confirm authority for review and execution separately. Retain read-only behavior until approved |
| Before D04 | Network, session, evidence and AI permissions exist only in SECURITY.md and ADRs. There is no effective Compose configuration to inspect | No implemented deviation can be established. Keep dispatch disabled until AT-13/14/17 and N-03 independently pass on isolated local infrastructure |
| Before release reconciliation | PLAN.md line 33 explicitly lists N-01–07, but test-matrix.md line 47 and traceability.md line 43 require N-08 | Risk of omitting release reconciliation. Treat N-08 as required and align the checklist in a separately authorized change |
| Test tooling debt | The three W1 probes above reveal gaps in status evidence, per-requirement mapping and supplemental references | Require manual review and retain revision-linked raw outcomes. Consider dedicated regression tests for the checker in a later ticket |
| Repository hygiene | README line 18 contains a stray quoted heading. Root and docs copies of AGENTS.md duplicate the same instructions. No project `.gitignore` is present | Cosmetic inconsistency and future drift or accidental staging risk. Review generated outputs, local secrets and evidence exclusions before scaffolding |

The proposed architecture preserves the registered-local-fixture restriction, synthetic data, reviewed catalog and advisory-only AI. No scope expansion, runtime plugin mechanism or extra application framework appears in the tree. Equally, no worker isolation, authorization, redaction or retention control has been proved. No target, external provider or live service was exercised during this review.

## 9. Dependencies and recommendations for Day 2

[PLAN D02](../PLAN.md) allocates seven hours and names [R01–R04](../risks.md). The checks below establish readiness only within the inspected shell.

| Dependency | Evidence and uncertainty | Required next decision or proof |
|---|---|---|
| R01 · machine and containers | `wsl --status` returned 50 and reported WSL absent. `Get-Command` did not locate Docker, docker-compose or Podman. Docker Desktop was absent at its standard path. Current C: free space was 20,872,261,632 bytes, about 19.4 GiB. Runtime reported 12 processors and a 7.36 GiB memory budget. Earlier CIM results record 7.36 GiB usable RAM | Environment owner to verify virtualization, approved container host, disk and resource headroom. The 16 GB planning assumption is not a hard pass threshold. No measured workload fit exists |
| R02 · policy and supply chain | No entitlement record, approved registry policy, complete license inventory or checksums in W1 | Owner to confirm source handling, registry access and applicable licenses before package acquisition |
| R03 · Java test strategy | No POM, integration harness or discovery result | Record JUnit decision and require nonzero discovered tests in each intended suite |
| R04 · toolchain | `java --version` and `javac --version` returned 21.0.12. `node --version` returned 26.13.1. `npm.cmd --version` returned 9.8.1. No `mvn` on PATH or wrapper in the tree | Align the JDK distribution and npm with ADR-002 or record reviewed alternatives. Verify wrapper checksum, resolved tree, lockfile and image digests during D02. Global Maven absence alone need not block a verified wrapper |
| Later dependencies | No approved fixture inventory, identity decision, model agreement or budget found. Ollama and LMS were absent from PATH, which does not exclude other local runtimes | D03 owner fixture approval, D04 role and network decisions, D08 provider isolation, D11 runtime choice. Model availability is not a D02 scaffolding prerequisite |

### Recommended sequence

1. **Preserve the reviewed snapshot.** Reconcile the working branch, obtain human review of the local-only scope and planning files, and establish a committed baseline reproducible in a fresh checkout. Verify the documentation checker there.
2. **Resolve the immediate environment and test decisions.** Record R01–R04 outcomes. If container prerequisites remain unavailable, keep service boot and isolation checks open. Do not substitute a mock pass.
3. **Start D02 only on developer initiation.** Keep the scope to the planned scaffold, wrapper, locks, initial OpenAPI contract, migration, health, logging, isolated idle worker and baseline tests. This review authorizes no implementation or installation.
4. **Require evidence for D02 closeout.** Capture exact commit and dirty-state details, commands, tool versions, exit codes, test counts, repeat clean builds, migration on an empty database and restart, healthy local services, loopback UI and verified network membership. Store sanitized outputs and link them to the matrix.

### Reproduction notes

Run from the project root. These commands inspect the current checkout. An independent reviewer needs W1's untracked inputs to reproduce the documentation check.

```powershell
git rev-parse HEAD
git status --porcelain=v2 --branch --untracked-files=all
git branch -avv
git log --all --format="%H %aI %s" --stat
git ls-tree -r --long HEAD
git diff --stat
git diff --cached --stat
git ls-files --others --ignored --exclude-standard
git stash list
Get-ChildItem -Force
Get-ChildItem -Force -Recurse -LiteralPath docs,scripts
Get-FileHash AGENTS.md,docs/AGENTS.md,docs/SPEC.md,scripts/check_day1_docs.py
python -B scripts/check_day1_docs.py
```

**Review disposition** — The Day 1 designs are ready for human review. The reviewed Git baseline and environment readiness remain open. D02 has not been started, and no product acceptance or release approval is asserted.
