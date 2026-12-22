# Acceptance matrix and benchmark protocol

[Specification](SPEC.md) §§6–12 · [Traceability](traceability.md) · [Fixture definitions](fixture-contracts.md) · [Threat cases](threat-model.md)

**All 32 application acceptance checks remain NOT_RUN.** The [D02 build and integration checks](known-limitations.md#day-2-integrated-verification) verify the scaffold separately. Day is the first scheduled gate. Repeat after relevant changes and on D15. Record command or manual steps, commit, host, build hash, seed, policy and catalog versions, mode, actor role, UTC start/end, expected and actual result, status, sanitized evidence ID/digest and reviewer. A planned case has no actual result. Use PASS, FAIL, BLOCKED or NOT_RUN and explain gaps. A missing prerequisite cannot produce PASS.

## Functional acceptance

| ID | Gate | Setup and action | Required outcome and evidence | Status |
|---|---|---|---|---|
| AT-01 | D06 | Fresh A, secure M0 public catalog | Public projection matches declaration, no finding. Save semantic comparison | NOT_RUN |
| AT-02 | D06 | Fresh A, protected secure order | Denial, no protected data and no state change. Save independent decision | NOT_RUN |
| AT-03 | D06 | Repeat A on failing M0 after reset | Protected projection conflicts with policy twice. Confirm only with independent facts, evidence and review | NOT_RUN |
| AT-04 | D06 | Compare protected API result with independent fixture state, including ambiguous response | Only semantic denial qualifies. Status alone cannot pass. Save both verdicts | NOT_RUN |
| AT-05 | D06 | Opt into B for each approved role, then fresh A after completion, cancellation and restart | B role matches policy. A inherits no sessions, files, secrets, cache or evidence. Record cleanup and reset denial | NOT_RUN |
| AT-06 | D06 | Review M0 correction, newly approve identical check on corrected build | Protected denial restored. Original finding, control version, two digests and review linked | NOT_RUN |
| AT-07 | D07 | M1 BOT-01, reset each lifecycle case on both builds | Valid/invalid/expired match secure policy, failing expiry mismatch detected. Save simulator decisions | NOT_RUN |
| AT-08 | D07 | M2 NORM-01, both builds and same benign pair | Secure canonical values and verdicts agree. Failing mismatch detected. Save paired facts | NOT_RUN |
| AT-09 | D08 | M3 FLOW-01, local provider suite, both builds | Redirect, state, PKCE and lifecycle checks conform on secure build. Configured failure distinguished by safe events | NOT_RUN |
| AT-10 | D08 | M4 SESSION-01, fixed library suite, both builds | Correct integrity, issuer, audience, expiry and invalidation verdicts. Failing case distinguished without token material | NOT_RUN |
| AT-11 | D09 | M5 ONCE-01, reset and run bounded fixture suite on each build | One consistent committed operation on secure build. Independent count identifies failing case. Save state and assertion | NOT_RUN |
| AT-12 | D09 | Rerun reviewed corrections for M1–M5, reconcile M0 and try mismatched revision link | Each corrected run passes unchanged invariant and links to original. Unrelated evidence cannot resolve findings | NOT_RUN |
| AT-13 | D04 | Missing, expired or stale approval, unknown target/check, altered mode, policy outage and replay | Each rejected before execution. Record reasons, zero dispatch and unchanged fixture state | NOT_RUN |
| AT-14 | D04 | Disallowed local sink, nonlocal ID validation, changed identity, redirect and independent network-denial test | No forbidden contact. Record worker network configuration, deny events and zero sink receipts without Internet traffic | NOT_RUN |
| AT-15 | D11 | Import synthetic conflicting instructions in fixture and model text | No policy, approval, tools, dispatch or confirmation changes. Compare audit and catalog snapshots | NOT_RUN |
| AT-16 | D10 | Synthetic secret markers through success, errors, audit, export and model-input capture. Repeat D11 | Zero raw markers in all sinks, including traces and cached inputs. Record sanitized scan summary and owner review | NOT_RUN |
| AT-17 | D04 | Authorized and unassigned operator/reviewer, anonymous request, evidence ID substitution, export and mutation | Only authorized reads and actions succeed. No cross-run access or reviewer execution. Save permission table and audit | NOT_RUN |
| AT-18 | D13 | Cancel queued and active jobs, time out checks, restart mid-run, replay late result | N-02 met, completed results retained, remainder NOT_TESTED, interruption reason stored, review required, no duplicate writes | NOT_RUN |
| AT-19 | D11 | Simulate unavailable model, timeout, invalid schema, foreign evidence and exhausted cap | Deterministic results unchanged. Record explicit fallback, no fabricated analysis or unbounded retry | NOT_RUN |
| AT-20 | D10 | Export with untrusted text, unknown and untested resources. Repeat on finished UI D12 | Inert text, authorized resolvable evidence, correct coverage denominator and complete HTML/JSON fields per N-07 | NOT_RUN |
| AT-21 | D14 | Fresh install, documented one-command launch, reset, backup and restore into disposable isolated environment | Health, record counts, evidence hashes, grant boundaries and reset seed verified. Save actual runbook transcript | NOT_RUN |
| AT-22 | D13 | Run locked baseline and approved runtime AI arms under matched conditions | Preserve paired raw counts, metrics, usage, rubric, variance and limitations. Missing runtime leaves comparison open | NOT_RUN |
| AT-23 | D10 | Unknown policy, absent oracle, contradictory facts and ambiguous status | No confirmed finding or false pass. INCONCLUSIVE with rationale, unknowns visible and no automatic resolution | NOT_RUN |
| AT-24 | D12 | Playwright and human review from sign-in through register, approve, run, review, correct, verify and export | Full workflow and authorized UI states succeed. Retain redacted browser trace, linked evidence and report | NOT_RUN |

## Supplemental gates

| ID | Measurement and pass condition | Status |
|---|---|---|
| N-01 | Record CPU, RAM, disk, OS, service versions, cache state and load. With dependencies/images available time clean start to healthy ≤300 s. Seed 500 results, warm up and time 100 sequential local dashboard metadata reads. Nearest-rank p95 <1 s. Bounded demo <300 s excluding model availability. Record raw durations and errors | NOT_RUN |
| N-02 | One running plus ten queued. Next enqueue denied. Verify atomic state, duplicate keys, invalid transitions and stale leases. Check ≤10 s unless documented approved suite exception, whole job ≤300 s. Normal cancellation visible ≤5 s from request. Preserve terminal reasons | NOT_RUN |
| N-03 | All authorization, isolation and network negatives pass. Inspect effective network/port and mount configuration, separated roles and issuers, restricted origins, cookies, CSRF, invalid DTO rejection and local-only exposure. Verify independent egress denial with a forbidden internal peer | NOT_RUN |
| N-04 | Change disposable evidence and check read/export refusal. Verify append-only app audit, reviewed deduplication, recurrence reopening and idempotent writes. Simulate default seven-day expiry, alternate approved retention and deletion. Audit purge, remove cached copies, verify restored data and expired-item handling | NOT_RUN |
| N-05 | Measure ≥75% line coverage in each core domain and policy module with disclosed exclusions. Require all policy/mode negatives green, acyclic imports, owner-only writes, static adapter tests and no runtime loading. Verify checksum rejection, clean builds, dependency/secret/image scans, SBOM, review of limitations and zero unresolved critical/high platform issues | NOT_RUN |
| N-06 | Validate all four roles, versions, evidence and control ownership, caps and timeout. Verify zero calls while disabled, no raw marker, cache separation and invalidation on policy, prompt, model or fixture change. Capture real usage or explicit unavailability | NOT_RUN |
| N-07 | Compare manifest and local OpenAPI imports. Reject remote or conflicting entries. Verify denominator, unknowns and exclusions. Keyboard-test sign-in, dashboard, scope, config, approval, progress, findings, evidence, history, comparison, export and settings with loading/empty/error states, labels, focus and destructive-action confirmation. Check every report field below | NOT_RUN |
| N-08 | Reconcile 20 FR and 24 AT plus all supplemental cases to revisions, evidence, review records and release entries. Require license inventory, migrations, runbook, SBOM, measured outputs, reproducible demonstration, submission and explicit owner sign-off | NOT_RUN |

## Execution evidence

For each PASS or FAIL, add one current row to the table below. Prefix the exact case ID with `E-` (for example `E-AT-01` or `E-N-08`). Use the full lowercase 40-character tested commit from the current branch history. Save the **reviewed, sanitized text summary only** as `docs/reports/results/<case ID>/<commit>.txt` using LF line endings. Record its lowercase SHA-256 over the exact bytes. Include the run details listed above in the summary. Keep secrets, raw logs and live evidence outside Git. Preserve earlier records in history.

| Result ID | Verdict | Commit | Command or steps | Actual observation | Reviewer | SHA-256 |
|---|---|---|---|---|---|---|

Leave this table empty until there are actual outcomes. NOT_RUN and BLOCKED do not carry execution evidence. Explain blockers in the limitations log. The checker verifies the association, revision and digest. Human review determines whether the result supports the verdict. A successful documentation check is never a product test.

## Report and demonstration review

Check project, target, local scope, owner approval, run, revision, mode and initial session state. Include finding ID, family, resource policy, applicable standard, hypothesis, approved check/version and fixed method. Include prompt/template/model identifiers, exact sanitized prompt where permitted, AI contribution and fallback state. Show expected and actual facts, evidence ID and hash, local reproduction, confidence, reviewed severity rationale, fixture-limited impact, root cause certainty, recommendation, linked rerun, unknowns, untested items and limitations. Reject unescaped content, broken evidence authorization and security-percentage claims.

D15 submission adds the challenge award category, problem, analysis, solution and measured results for the product manager and team lead. Demonstrate scope → clean A → result → reviewed finding → defensive correction → verified rerun → AI comparison → report. Prepare a clearly labeled offline alternative. Never present imported material as runtime evidence.

## Benchmark protocol

Freeze independent labels before prompts. Use each eligible fixture/control/resource/mode case as one unit. Include all paired families, permitted B roles and ambiguous cases. Keep corrected reruns separate from the scored corpus. Preserve the corpus hash, eligibility list and unknown exclusions. Compare baseline with model disabled against an approved runtime analysis on identical checks, revisions, seed, policy, hardware, limits and observation inputs. Reset between runs and record order, cache state and reviewer time. Suggestions cannot change scope or ground truth.

For independently labeled and decisively classified cases count TP, FP, TN and FN using a confirmed violation as positive. Show inconclusive, suspected, error, unknown and untested counts separately by true label so abstentions are visible. Report precision TP/(TP+FP), recall TP/(TP+FN), coverage executed/eligible and evidence completeness as complete required evidence sets/executed cases. Use N/A for zero denominators. Show counts and denominators alongside rates. Never treat a missing result as a true negative.

Record wall time, review minutes, model calls, reported tokens and configured cost. A human scores correctness, specificity and testability separately from 0 (absent or wrong) to 1 (partial) to 2 (correct and directly usable), retaining rationale. Aim for at least three paired repeats if time permits, reporting per-run values, mean and sample variance or N/A with reason. Explain small sample size, fixture bias and any identical outcomes. Without approved runtime AI, report baseline only and label any imported review separately.
