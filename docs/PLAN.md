# AI RedTeam · 15-day delivery plan

[Master schedule](SPEC.md) §§10–12 · One developer · 100 estimated hours · 15 calendar days · P0 only

**D01 is administratively closed. D02 is approved and unmerged. D03–D15 are NOT_STARTED.** The developer initiates each day. The table preserves the master estimates including the shorter final buffer day. Estimates include planning, integration, review and documentation. No elapsed work hours or future test outcomes are implied.

## Charter and delivery rules

Demonstrate a synthetic order/approval invariant from declared policy through independently observed failure, reviewed correction and matched passing rerun. Cover M0 and all five challenge families, both isolated modes, a fair deterministic comparison and an honest AI contribution. A URL alone grants no execution. [Security rules](../SECURITY.md) apply even during demonstrations.

For every ticket, read the repository instructions, specification, this plan, relevant ADRs and existing tests. Confirm the prior gate. Refine edge cases with sanitized inputs, state files and criteria, obtain required owner decisions and work on one branch. Implement a small slice and its tests, run them locally, review the diff and negative cases independently, then update traceability, limitations, evidence and release notes. A human reviews and merges. Budget about 45 minutes each for planning and closeout, 3–4 hours building and 1.5–2 hours testing on a typical day. Protect testing when time is short.

## P0 backlog

Each Dxx is a ticket. Dependencies include the preceding daily gate. Additional dependencies are named where they determine whether work can safely proceed. AT and N identifiers refer to the [test matrix](test-matrix.md).

| Ticket | Hours | Depends on | Deliverable and primary files | Exit evidence required |
|---|---:|---|---|---|
| D01 | 6 | SPEC, AGENTS | Charter, Git and root instructions, ADRs, risks, threat model, fixtures, traceability and tests in docs | 20 FR, 24 AT, M0–M5 and all NFRs mapped, 100 h reconciled, pins reviewed, scope confirmed and clean reviewed baseline |
| D02 | 7 | D01, R01–R04 | Scaffold backend, worker, frontend, infra and scripts. Add wrapper, lock, OpenAPI skeleton, initial database migration, health, logging and test harness. Update README | Repeated clean builds, nonzero baseline tests, migration on empty DB and restart, health up, UI loopback only, idle worker isolated, actual setup commands recorded |
| D03 | 7 | D02, owner inventory | Build fixtures only, seed/reset, access manifest, secure/failing profiles and independent oracle. Freeze corpus labels | Both profiles self-test locally with expected assertions, repeated reset has identical seed/state, build hashes recorded, no platform dispatch or public ports |
| D04 | 7 | D03, identity and network decisions | backend identity, scope and inventory import, approval API, worker verifier, infra network rules and access tests | AT-13/14/17 and N-03 pass, including negative egress, real worker isolation and evidence authorization on synthetic records. Block dispatch until green |
| D05 | 7 | D04 denial gate | backend assessment, catalog, audit, minimal sanitized evidence, read projections, worker and frontend registration/progress | Approved fixed local smoke check persists and displays, invalid transitions rejected, N-02 limits and N-05 boundary checks exercised. Sprint 1 |
| D06 | 7 | D05, clean contexts | M0 modes, synthetic secret references, independent oracle, minimal finding, review and regression linkage | AT-01–06 pass with redacted artifacts, matching corrected run and cross-mode cleanup |
| D07 | 6 | D06, fixture contracts | M1 simulator and M2 benign normalization checks in fixtures, catalog, worker and results UI | AT-07/08 pass on both profiles, expected/observed assertions and resets recorded |
| D08 | 7 | D07, isolated local identity | M3 fixed conformance suite and M4 library validation in fixtures, catalog and worker | AT-09/10 pass in both profiles, realm separation proven and no raw material in logs |
| D09 | 7 | D08, suite budget | M5 fixed integration suite, independent state read, complete paired corpus and corrected reruns | AT-07–12 pass with frozen revisions, linked results and all six families represented. Sprint 2 |
| D10 | 7 | D09 evidence | Harden backend evidence, hashing, retention, deduplication, review and regression links. Produce real sample report | AT-16/20/23 and N-04 pass, evidence reads revalidated, ambiguity handled and sample trace reproducible |
| D11 | 7 | D10, provider decision | ai port, four roles, schema, prompts, history, cache, privacy and usage controls | AT-15/19 and N-06 pass, rerun AT-16 with provider boundary. Record actual approved call or degraded state with runtime gate open |
| D12 | 7 | D11, reviewed projections | frontend sign-in through export, dashboard, settings, history, comparison, linked rerun and backend HTML/JSON | AT-20/24 and N-07 pass including keyboard/error states and report fields. Sprint 3 requires actual AI evidence |
| D13 | 6 | D12, frozen corpus | Run regression and performance suites, matched benchmark, coverage, threat review, dependency and secret scans, SBOM | AT-18/22, N-01–07 measured, sanitized outputs and prioritized defect register retained. Mark runtime comparison blocked if unavailable |
| D14 | 7 | D13 defects | Fix P0 defects, scripts for setup, one-command launch, reset, backup/restore, README, runbook, release candidate and rehearsal | AT-21 passes on fresh environment, restored manifests match, defects retested, safety gates green, rehearsal timed |
| D15 | 5 | D14 candidate, human reviewer | Integration buffer, rerun suite, final submission, demo script, release checklist, review records, handover and separate roadmap | All P0 evidence reconciled, AT-01–24 and N-01–08 passed, no critical/high issues, owner signs release or records INCOMPLETE. Sprint 4 |

## Phase gates

| Phase | Hours | Measurable completion rule |
|---|---:|---|
| S1 · Days 1–5 | 34 | Reproducible boot, repeatable reset, all D04 denials green and one approved local result visible after persistence. No active worker checks before D04 passes |
| S2 · Days 6–9 | 27 | AT-01–12 all green, independent secure/failing evidence for six families, corrected links and zero mode leaks |
| S3 · Days 10–12 | 21 | AT-15/16/19/20/23/24 pass, approved runtime analysis recorded, reviewed finding traceable to verified rerun and escaped export. Degraded demo alone leaves gate open |
| S4 · Days 13–15 | 18 | Full rerun green, measured NFRs and matched benchmark, restored backup, SBOM and review records, no outstanding critical/high platform issues or missing approvals |

Critical path runs from fixture isolation through bounded jobs, six control families, evidence and AI to release tests. If time or memory runs short, remove P1 polish, retain HTML/print, run services selectively and keep one worker. Never reduce security, acceptance coverage or the five categories. Record failed gates and safe demonstration limits. No commitments after Day 15.

P1 after all P0 gates covers optional PDF, additional fixture pairs, visualization and accessibility refinements and local CI. P2 includes broader catalog coverage, enterprise identity, tenant separation, integration, scheduling, distributed workers and commercial packaging. SPEC §13 phases A–C are roadmap only. Future gates would require documented customer validation, independent security and legal review before pilots, then measured demand and tested recovery before scaling.

## Day 1 closeout

17 December 2026 · The [Day 1 report](reports/day-1-implementation-status.md) records the owner’s sign-off on scope, architecture and the local documentation checkpoint. The [observations and validation log](known-limitations.md) records the follow-up and remaining validation gaps. D13 measures N-01–07. D15 also requires N-08, including the release decision. All product evidence is pending. D02 starts only on explicit developer initiation.

16 December 2026 · [Workstation update](known-limitations.md#windows-workstation-update--16-december-2026). Java and npm match ADR-002. WSL and Docker Desktop are installed. R01 remains open for a restart and live Docker engine verification. D02 remains unstarted.

## Day 2 progress

17 December 2026 · The [Java build baseline](known-limitations.md#day-2-java-build-baseline) passed repeated clean builds and three standalone JUnit 5 tests. Both negative checks failed as expected. The README covers this build only. The rest of D02, including application startup and integration evidence, remains open. All 32 application checks remain NOT_RUN.

18 December 2026 · The [Quarkus bootstrap](known-limitations.md#day-2-backend-bootstrap) passed two clean builds with three baseline and three packaged integration tests per run. The backend serves health checks on loopback and emits JSON logs.

18 December 2026 · **D02 implementation complete, pending human review.** The [integrated run](known-limitations.md#day-2-integrated-verification) verified the versioned API skeleton, locked UI build, private PostgreSQL migration and restart, loopback health and UI, isolated idle worker and [documented setup](../README.md#build-and-verify-day-2). Two clean builds each passed seven Java tests. All three browser checks passed. The 32 product acceptance checks remain NOT_RUN. No D03 work or approval is implied.

22 December 2026 · **D02 remains IN_REVIEW.** The [independent investigation](reports/day-02-defect-investigation.md) reproduced all seven local scaffold checks. D03 entry remains blocked by the incomplete Git handoff, missing revision-linked human disposition, pending fixture owner inventory and missing automated isolation check before startup. No product acceptance status changed.

22 December 2026 · **Correction update, D02 IN_REVIEW.** The [resolution record](reports/day-02-defect-resolution.md) supersedes the investigation's blocker list. The integrated candidate `95485da21e585ce360af7dfd3644748d6eff11d3` passed two clean offline builds, the session regressions and live integration. The owner approved the [inventory only](fixture-contracts.md#inventory-and-authority). D2-02 still needs human disposition of the tested revision. Human merge and explicit D03 initiation remain pending. No dispatch or product acceptance is implied.

22 December 2026 · **Owner approval recorded.** The [D2-02 decision](reports/day-02-defect-resolution.md) approves the tested Day 2 candidate for a GitHub branch push only. The owner instructed that the branch remain unmerged. D03 has not started.
