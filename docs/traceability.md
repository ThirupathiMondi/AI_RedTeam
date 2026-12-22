# Requirement traceability matrix

[Baseline](SPEC.md) §§1–12 · [Backlog](PLAN.md) · [Verification procedures](test-matrix.md) · 2026-12-15

All twenty requirements are P0. **All application checks remain NOT_RUN.** Evidence entries describe what to collect. The release key is a reserved entry in the D15 release notes, never a claim of completion. For each ticket append the actual revision, command, result, sanitized artifact reference and review decision to its release key. Missing evidence keeps the gate open.

| ID | Required behavior and boundary | Tickets | Tests | Required evidence → release key |
|---|---|---|---|---|
| FR-01 | Owner attests exact registered local scope. Reject missing, nonlocal or stale authority | D03 D04 D05 | AT-13 AT-14 AT-24 | Registration, policy hash and deny audit → RN-01 |
| FR-02 | Clean A distinguishes public, protected and unknown by semantics | D03 D06 | AT-01 AT-02 AT-03 AT-04 AT-05 AT-23 | Initial-state record, policy comparison and oracle → RN-02 |
| FR-03 | B is separately approved with synthetic accounts, isolated stores and disposal | D04 D06 | AT-05 AT-17 N-03 | Opt-in, role, cleanup and isolation trace → RN-03 |
| FR-04 | Owner manifest and local OpenAPI import preserve trust boundaries, uncovered resources and unknowns | D03 D04 D12 | AT-20 AT-23 N-07 | Versioned inventory diff, eligible denominator and unknown list → RN-04 |
| FR-05 | Versioned paired M1–M5 checks plus mandatory M0 | D03 D06 D07 D08 D09 | AT-01 AT-03 AT-07 AT-08 AT-09 AT-10 AT-11 AT-12 | Six sets of paired assertions and rerun links → RN-05 |
| FR-06 | Four structured AI roles with actual approved runtime contribution distinguished from fallback | D11 D12 D13 | AT-15 AT-19 AT-22 N-06 | Model and prompt versions, validated references and real invocation record → RN-06 |
| FR-07 | Deterministic policy and independent oracle decide outcomes with review | D03 D05 D06 D09 D10 | AT-03 AT-04 AT-11 AT-23 | Repeated typed mismatch and review record → RN-07 |
| FR-08 | Durable bounded jobs, invalid-transition rejection, cancellation and recovery | D05 D13 | AT-18 N-02 | Queue and transition history, timings and retained results → RN-08 |
| FR-09 | Redacted immutable evidence, manifest, timestamps, revisions and retention | D05 D10 D14 | AT-16 AT-21 N-04 | Digest and recovery checks plus deletion audit → RN-09 |
| FR-10 | Separate certainty from finding state, deduplicate and support reopening | D06 D10 D12 | AT-06 AT-12 AT-23 N-04 | Stable fingerprint, state history and recurrence decision → RN-10 |
| FR-11 | Defensive recommendation, human-reviewed correction and matched verification | D06 D09 D10 D12 | AT-06 AT-12 AT-24 | Change review and original-to-rerun link → RN-11 |
| FR-12 | Authorized dashboard, scope, history, evidence, findings and escaped HTML/JSON | D05 D10 D12 | AT-17 AT-20 AT-24 N-07 | Browser trace, field checklist and both exports → RN-12 |
| FR-13 | Fair baseline and AI comparison with limitations | D03 D11 D13 D15 | AT-22 N-01 N-06 | Corpus digest, paired metrics, timing and variance → RN-13 |
| FR-14 | Platform authentication and server-side permissions independent of target roles | D04 D12 | AT-17 AT-24 N-03 | Permissions matrix, resource denials and review audit → RN-14 |
| FR-15 | Independent fail-closed local execution, isolation and no model tools | D04 D05 D11 D13 | AT-13 AT-14 AT-15 N-03 | Network and dispatch denials with zero forbidden effects → RN-15 |
| FR-16 | Health, safe logs, metrics, setup, reset and recovery | D02 D03 D05 D13 D14 | AT-18 AT-21 N-01 N-04 | Runbook, health logs, metrics and restored manifest → RN-16 |
| FR-17 | AI minimization, validation, human review, cache, caps and fallback | D10 D11 D13 | AT-15 AT-16 AT-19 N-06 | Redaction tests, budget ledger and fallback reason → RN-17 |
| FR-18 | Static control, identity, evidence and model interfaces without runtime loaders | D01 D02 D05 D11 | N-05 N-06 | Dependency check, adapter contracts and artifact inventory → RN-18 |
| FR-19 | Requirement to ticket to test to evidence and release notes | D01 D13 D15 | N-08 | Reconciled release index and review records → RN-19 |
| FR-20 | One-command local demonstration, submission, exact permitted prompt/method and limitations | D12 D14 D15 | AT-20 AT-21 AT-22 AT-24 N-08 | Rehearsal, report, script, offline labels and handover → RN-20 |

## Cross-cutting requirements

Local N identifiers make SPEC §8 and release exit criteria independently auditable. Each release entry inherits the applicable gates below.

| ID | Requirement | Tickets | Acceptance and release evidence |
|---|---|---|---|
| N-01 | Startup, metadata latency and demo duration | D02 D13 D14 | Timed conditions, distribution and sample size → RN-16 |
| N-02 | Capacity, deadlines, cancellation and recovery | D05 D13 | AT-18 plus boundary timings → RN-08 |
| N-03 | Egress, least privilege, isolation, session security and validation | D04 D06 D13 | AT-05 AT-13 AT-14 AT-17 plus network and browser review → RN-15 |
| N-04 | Sanitization, retention, integrity, audit and restoration | D05 D10 D14 | AT-16 AT-18 AT-21 plus manipulation and purge checks → RN-09 |
| N-05 | Core coverage, dependencies, architecture and security quality | D02 D05 D13 D15 | Coverage, scans, SBOM, negative test and review records → RN-18 |
| N-06 | Model privacy, reliability and usage | D11 D13 | AT-15 AT-16 AT-19 AT-22 plus budget/cache tests → RN-17 |
| N-07 | Inventory, accessibility, report completeness and safe presentation | D04 D12 | AT-20 AT-23 AT-24 plus import and keyboard checks → RN-12 |
| N-08 | SDLC trace, challenge submission and release approval | D01 D14 D15 | AT-21 AT-22 AT-24 plus release reconciliation → RN-19 RN-20 |

Threat-specific negative cases are indexed in the [threat model](threat-model.md). For M0–M5 the [fixture contract](fixture-contracts.md) binds a stable control ID to the oracle used by each AT. No standards certification or unmeasured coverage is implied.

## D01 follow-up · FR-19 and N-08

The [checker](../scripts/check_day1_docs.py) keeps minimum per-requirement test links and per-gate acceptance and release references independent of these editable rows. Review changes to those minimums alongside this matrix. Additional valid tests may be assigned without deleting existing coverage. The [regression suite](../scripts/test_day1_docs.py) exercises the Day 1 review cases. The [execution evidence contract](test-matrix.md#execution-evidence) applies to both AT and N results. These engineering checks leave FR-19 partial and N-08 NOT_RUN until the full release trail exists.

16 December 2026 · FR-16 and FR-19. The [workstation record](known-limitations.md#windows-workstation-update--16-december-2026) covers host prerequisites only. The engine check awaits a restart. AT-21, N-01, N-05 and N-08 remain NOT_RUN.

17 December 2026 · FR-16 and FR-19. The [workstation follow-up](known-limitations.md) confirmed Docker connectivity. The [Day 1 sign-off](reports/day-1-implementation-status.md) closes the administrative review only. FR-19 remains partial and all 32 application checks remain NOT_RUN, including N-08.

## D02 Java build · FR-16, FR-18 and N-05

17 December 2026 · The [Maven parent](../pom.xml) enforces Java 21 and Maven 3.9.16. The [backend module](../backend/pom.xml) has test dependencies only. [BuildBaselineTest](../backend/src/test/java/local/airedteam/BuildBaselineTest.java) verifies the runtime, class file version and standalone Jupiter classpath. The [build results](known-limitations.md#day-2-java-build-baseline) support repeatability and test discovery. Product readiness, architecture enforcement, coverage and review evidence remain outstanding for RN-16 and RN-18.

## D02 backend bootstrap · 18 December 2026

- FR-16 / N-01 / RN-16. The [runtime settings](../backend/runtime/src/main/resources/application.properties) and [bind guard](../backend/runtime/src/main/java/local/airedteam/LoopbackOnly.java) restrict the backend listener and configure JSON logging. [BackendHealthIT](../backend/src/test/java/local/airedteam/BackendHealthIT.java) checks startup through three health responses, log fields and rejected configuration. [Timings](known-limitations.md#day-2-backend-bootstrap) are for the backend alone.
- FR-18 / N-05 / RN-18. The [runtime module](../backend/runtime/pom.xml) owns the Quarkus BOM. The [test module](../backend/pom.xml) uses JUnit 5 in a separate JVM. The integration suite checks classpath separation and the packaged dependency list. Broader architecture, coverage and supply-chain evidence remain open. No AT or N result changed.

## D02 release notes · 18 December 2026

Working tree based on `cf9bc04`. [Integrated verification](known-limitations.md#day-2-integrated-verification) passed locally. Human review and merge are pending.

| Release entry | Delivered evidence | Remaining boundary |
|---|---|---|
| RN-16 · FR-16 / N-01 | [Build](../scripts/build-day2.ps1) and [verification](../scripts/verify-day2.ps1) exercise startup, health, [UI](../frontend/src/main.tsx), [browser checks](../frontend/tests/health.spec.ts), migration, restart and cleanup | Health reflects the backend process. No recovery or performance acceptance claim |
| RN-18 · FR-18 / N-05 | [Contract test](../backend/src/test/java/local/airedteam/ContractTest.java), [private infrastructure](../infra/compose.yaml), [migration job](../backend/migration/pom.xml) and [idle worker](../worker/src/main/java/local/airedteam/worker/IdleWorker.java) with artifact and isolation checks | No active dispatch or D04 assurance claim |
| RN-19 · FR-19 | [D02 gate](PLAN.md#day-2-progress) links the measured run to this implementation | Release reconciliation and all 32 AT and N outcomes remain pending |

22 December 2026 · [D02 investigation](reports/day-02-defect-investigation.md) on the fingerprinted working files based on `cf9bc04`. RN-16 covers the repeated offline builds, health, browser, database restart and persistence observations. RN-18 covers worker packaging and idle isolation. FR-15 preflight enforcement and RN-19 integrated revision and human review remain open. These engineering checks leave all 32 AT and N statuses unchanged.

## D02 correction evidence · 22 December 2026

Tested commit `95485da21e585ce360af7dfd3644748d6eff11d3`. The [resolution log](reports/day-02-defect-resolution.md#execution-record) records commands, outcomes, recovered failures and artifact digests. These are scaffold checks only. No AT or supplemental gate verdict changed.

| Release references | Correction and evidence | Remaining boundary |
|---|---|---|
| RN-01/04/07/13 · FR-01/04/07/13 | D2-03 · [Owner inventory decision](fixture-contracts.md#inventory-and-authority) compared with the four declared resources and invariant | No fixture implementation, execution or corpus approval |
| RN-15/18 · FR-15/18, N-03/05 | D2-04 · [Policy](../scripts/day2-session.ps1) checked before build, 17 denials in [session tests](../scripts/test-day2-session.ps1), actual idle isolation verified | Active denials remain D04 |
| RN-16/18 · FR-16/18, N-01/05 | D2-05/06/13 · [Bundle inputs](../backend/src/test/java/local/airedteam/UiBundleTest.java), packaged assets, health contract, two expected mutation failures, 12 browser checks | No dashboard workload or business API |
| RN-16 · FR-16, N-04 | D2-11/17 · 12 cleanup cases, real session teardown, [V2](../backend/migration/src/main/resources/db/migration/V2__audit_event_nonblank.sql) validated before and after restart | No populated upgrade, authorization or restore claim |
| RN-19 · FR-19, N-08 | D2-01/02 · Git inventory, clean clone, two builds and live verification tied to the tested commit. [Owner approval](reports/day-02-defect-resolution.md) recorded 22 December 2026 | Branch push only. Merge excluded and N-08 remains NOT_RUN |
