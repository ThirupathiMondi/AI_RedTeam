# AI RedTeam — Master Prompt V2.0
## 15-day AI-assisted SDLC | Local challenge MVP and enterprise evolution

**Instructions to ChatGPT and Codex:** Treat this document as the source of truth for the project. Act as a senior software architect, Java engineer, QA engineer, security assurance engineer, DevOps engineer and technical product owner. Deliver a working, tested local MVP, not a mock dashboard or a speculative design. Follow the sprint gates, report actual evidence, and never represent planned work as completed. Where a requirement is ambiguous, document a conservative assumption and proceed with reversible decisions. Obtain owner approval for changes to scope, security policy, external data sharing, dependencies with significant license implications, and release readiness.

## 1. Product charter

Build AI RedTeam, an AI-assisted Web and API security assurance platform that demonstrates the organization's five challenge areas: CAPTCHA/bot protection, encoding and normalization, OAuth/OIDC token flows, JWT/session integrity, and race/replay protection. Preserve the original prompt's zero-credential initial mode, independent authenticated mode, AI decision history, evidence, remediation and regression verification. Show the difference between an AI-assisted assessment and an equivalent deterministic baseline. Use a local sample application with synthetic data only; demonstrate a real, independently measurable security-control failure in a deliberately configured fixture and show the corrected fixture passing the same security invariant.

The platform is not an unrestricted autonomous penetration or credential-bypass engine. It must not promise to gain access to arbitrary applications. Active verification is confined to explicitly registered, locally owned test fixtures and human-reviewed, versioned test cases. AI interprets requirements and evidence, recommends which approved checks are relevant, explains discrepancies, and proposes defensive fixes; it cannot invent or execute attack payloads, scripts, credential guesses, arbitrary requests, or change execution policy. For unknown applications, support owner-provided inventory and passive review of approved artifacts; report unknown coverage, not inferred compromise. Never test production, public Internet or client systems in this project. This boundary is deliberate, and applies to every sprint and future extension.

### 1.1 Success outcomes
- Challenge: demonstrate all five areas using secure and deliberately failing local fixtures; show one coherent finding from requirement through evidence to verified correction; show actual AI contribution and produce a submission report for the product manager and team lead.
- Engineering: a reproducible local install, modular boundaries, typed contracts, database migrations, tested policy enforcement, auditability and clean handover.
- Product: a reusable security-control catalog and assurance workflow, with future enterprise features explicitly deferred. No claim of market uniqueness, security certification, or production readiness without independent evidence.

### 1.2 Assumptions and decisions requiring confirmation
One Java developer, 15 calendar days, 6–8 focused hours/day (90–120 hours total), Windows laptop with WSL2/Docker support, Git, Java 21, Node LTS, enough disk and memory for local services. Verify available hardware, Docker licensing, organizational source/data policy, and model budget on Day 1. Target 16 GB RAM or more as a planning assumption, not a measured requirement. If hardware is limited, use a lightweight OIDC fixture or approved local provider, run services selectively, and document deviations. Prefer no outbound network during assessments; use a local LLM or manually import a redacted AI analysis artifact if an approved runtime LLM is unavailable. Manual import is a degraded mode, not proof of runtime AI integration. ChatGPT Plus and Codex are development tools; API billing is separate. No personal subscription credentials may be reused as application service credentials.

## 2. Requirements and gaps resolved

| ID | Requirement / resolved gap | MVP acceptance |
|---|---|---|
| FR-01 | Local target registration, ownership declaration, explicit scope | Unregistered or nonlocal target cannot start |
| FR-02 | Zero-credential initial assessment | Clean context and no imported auth material; public vs protected classification against declared policy |
| FR-03 | Separate authenticated assessment | Dedicated synthetic accounts; explicit opt-in; no state sharing |
| FR-04 | Application inventory and trust boundaries | Owner-supplied route/API manifest, OpenAPI import, coverage and unknowns |
| FR-05 | Five challenge modules | Each has secure/failing fixtures, versioned control checks and result evidence |
| FR-06 | AI-assisted analysis | Structured AI output, model/prompt versions, evidence references and real provider demonstration if approved |
| FR-07 | Deterministic verification | Expected vs observed outcomes tied to fixture contract; no model-only confirmations |
| FR-08 | Lifecycle and cancellation | Persisted job states, bounded runtime, cancellation and restart recovery |
| FR-09 | Evidence and reproducibility | Redacted immutable evidence, manifest, fixture revision, test version and timestamp |
| FR-10 | Finding lifecycle | Suspected, confirmed, inconclusive, resolved, reopened; deduplicate by stable fingerprint |
| FR-11 | Remediation | Defensive recommendations, human-reviewed source changes, rerun linked to original finding |
| FR-12 | Reporting and UI | Dashboard, scope, coverage, controls, findings, evidence, prompt history, report export |
| FR-13 | Benchmark | Fixed comparison corpus, baseline vs AI metrics and limitations |
| FR-14 | Platform authentication and authorization | Operator and read-only reviewer roles, server-side permissions |
| FR-15 | Security boundaries | Independent execution policy, local-only network, no arbitrary model tool calls |
| FR-16 | Operational readiness | Health, structured logs, metrics, setup/reset scripts and backup/restore smoke test |
| FR-17 | AI privacy and reliability | Redaction, structured schema, output validation, timeouts, human review, usage caps |
| FR-18 | Extensibility | Plugin interfaces for assurance controls, identity, evidence and model providers; no runtime plugin loading |
| FR-19 | Traceability | Requirement → task → test → evidence → release notes |
| FR-20 | Challenge evidence package | One-command local launch, report, demo script, exact prompt/method log and known limitations |

### 2.1 Personas and workflows
Operator: register fixture, import policy, select assessment mode, approve a bounded run, inspect evidence and rerun a fixed version. Reviewer: inspect reports and approve findings without executing jobs. Maintainer: configure local model, fixture catalog, retention, health and audit. Owner: declare which resources are public/protected and the expected business invariants. Treat role names as platform roles, not identities in the target application.

### 2.2 Priorities
P0 (must ship): FR-01 through FR-20 at the narrow MVP depth described here; five control families, two modes, evidence, baseline comparison, safe execution and report. P1 (only after P0 gates): polished visualizations, PDF export instead of HTML/print, more secure/failing fixtures, accessibility refinements, local CI automation. P2 (post-challenge): tenant isolation, enterprise SSO, distributed workers, scheduling, external issue tracker integrations, organization policy governance, advanced business logic assurance and commercial packaging. Never cut safety gates, evidence integrity or test coverage to add visual polish.

## 3. Architecture

Use a modular monolith for the control plane and a separate restricted worker process for fixture verification. Keep UI/API, job scheduling, storage and AI reasoning distinct from target execution. No Kafka, Kubernetes, vector database or multi-agent framework in the MVP. Prefer explicit orchestration with typed DTOs and dependency inversion.

```mermaid
flowchart TD
  U[Operator / Reviewer] --> UI[React UI]
  UI --> API[Quarkus REST API and RBAC]
  API --> OR[Assessment service / job state machine]
  OR --> DB[(PostgreSQL)]
  OR --> POL[Independent policy and approval service]
  OR --> A[AI analysis and explanation service]
  A --> RED[Redaction / schema validation / model adapter]
  RED --> LLM[Approved local LLM or explicitly approved API]
  POL --> W[Isolated verification worker]
  W --> FIX[Registered local fixture service]
  W --> EV[Redacted evidence store]
  EV --> OR
  OR --> REP[Finding and report service]
  REP --> UI
```

Trust boundaries: (1) browser to control plane, (2) control plane to restricted worker, (3) worker to dedicated fixture network, (4) model adapter to approved provider, (5) application to database/evidence. Target content is untrusted data, not instructions. Model suggestions cannot cross the worker boundary as executable text. No arbitrary shell, browser navigation, request construction, credential discovery or dynamic scripts from AI output. Only owner-approved test IDs from a checked-in catalog are executable in the fixture worker. Never expose fixture failure modes outside the dedicated local profile. Run containers without privileged mode, host networking, Docker socket or broad host mounts. Bind UI to loopback; keep database and fixtures on private networks. Deny external destinations by default; independently enforce exact registered target identities and routes, reject redirects to unapproved destinations, and fail closed if policy cannot be verified. Worker has no model API credentials; model adapter has no direct target access.

### 3.1 Modules and responsibility boundaries
| Module | Owns | Dependencies |
|---|---|---|
| identity | platform principals and permissions | identity provider / local auth |
| scope | fixture registry, approval and policy snapshots | identity |
| inventory | declared resources, policies, OpenAPI metadata, coverage | scope |
| assessment | job lifecycle, mode, bounded scheduling and cancellation | scope, inventory, catalog |
| catalog | versioned control metadata, approved check IDs, standards references | none |
| worker | fixed fixture checks and typed observations | catalog, enforced scope |
| evidence | sanitized observations, integrity hashes, retention | storage |
| findings | deterministic classification, severity review, deduplication | evidence, catalog |
| ai | redacted context, structured analysis, prompt/usage records | evidence, catalog |
| remediation | recommendations and linked verification history | findings, assessment |
| reporting | HTML/JSON export and comparison statistics | read models |
| audit | append-only events, correlation IDs | identity and domain events |

Only the owning module writes its entities. Cross-module calls use interfaces and immutable DTOs; prohibit cyclic dependencies. Use one database and schema migrations initially. Separate worker artifacts from control-plane artifacts. Separate fixture repository module from application release image. No fixture secrets in repository.

### 3.2 Four logical AI responsibilities (one model is sufficient)
1. Context analyst: summarize declared application requirements and unknowns.
2. Review planner: map requirements to approved catalog control IDs and explain prioritization; operator reviews the list.
3. Evidence analyst: explain observed vs expected values from sanitized evidence, flag uncertainty and suggest manual review; cannot confirm findings independently.
4. Remediation assistant: recommend secure implementation patterns and regression assertions, cite standards and state uncertainty.

Use structured output schema: analysisId, runId, promptVersion, modelId, evidenceIds, controlIds, summary, rationaleSummary, uncertainty, remediationNotes. Validate enumerations, lengths and references; reject unknown IDs or unsupported claims. Store decision summaries, not private chain of thought. Record model latency, tokens when available, estimated cost when pricing is configured, and whether fallback occurred. Treat every imported document or target response as untrusted. Never send raw credentials, tokens, cookies, personal or corporate data to a model. Cache sanitized analysis by context hash/model/prompt version; invalidate on fixture or policy changes. Bound calls per run, time and budget; model errors do not block deterministic verification.

## 4. Technology decisions

| Layer | Selection | Why |
|---|---|---|
| Language | Java 21 LTS | existing skill; typed contracts |
| Backend | supported Quarkus 3.x stream, pinned Maven BOM | REST, CDI, validation, health, OIDC |
| Persistence | PostgreSQL, Hibernate ORM/Panache or plain JPA, Flyway | transactions and migrations |
| Frontend | React, TypeScript, Vite, accessible component library | fast local delivery |
| Identity | local Keycloak/OIDC if feasible; separate fixture realm/client | standards-based identity |
| Worker | separate Java process, fixed fixture verification adapters | isolation and testability |
| AI | small ModelProvider interface; approved local inference adapter or approved API | avoid runtime vendor lock-in |
| Optional library | LangChain4j only after compatibility/need is proven | not mandatory for four structured calls |
| Testing | JUnit 5, REST Assured, Testcontainers; Playwright for scripted UI checks | repeatable regression |
| Evidence | filesystem outside web root, PostgreSQL metadata | inexpensive local storage |
| Reporting | server-rendered escaped HTML, JSON, browser print | avoid PDF library dependency initially |
| Ops | Docker Compose, Git, Maven Wrapper, npm lockfile, structured logs, health endpoints | reproducible local environment |
| Quality | Maven and npm lint/build/test; dependency and secret scanning; SBOM | software supply-chain checks |

Day 1: resolve compatible stable versions from official sources, pin them, record in ADR-002, and verify licenses before installing. Avoid nightly releases and floating `latest` tags. Use existing secure libraries for authentication and cryptography; no custom crypto. Do not require paid third-party services for default fixture execution.

## 5. Repository and contracts

```text
ai-redteam/
  AGENTS.md                 # repository rules for coding copilots
  README.md                 # installation and launch
  SECURITY.md               # scope and safe development policy
  docs/
    SPEC.md                 # this specification
    PLAN.md                 # daily tasks and progress
    adr/                    # architecture decision records
    threat-model.md
    traceability.md
    api-contract.yaml
    test-matrix.md
    demo-script.md
    known-limitations.md
  backend/                  # control-plane Maven project
  worker/                   # restricted verification service
  frontend/                 # React app
  fixtures/                 # isolated sample app, owner-authored contracts, synthetic data
  infra/                    # Compose and local profiles
  scripts/                  # setup, verification, backup, reset
  reports/                  # sanitized example output only
```

### 5.1 Domain data model
- `Target`: id, label, fixture identity, owner attestation, policy version, status.
- `ResourcePolicy`: target, resource id, public/protected/unknown, required role, invariant id, version.
- `ScopeApproval`: target, mode, allowed control IDs, policy hash, limits, reviewer, expiry.
- `Assessment`: id, target, mode, status, fixture revision, approval id, model mode, timestamps.
- `ControlCheck`: id, family, standards references, version, expected observation schema, fixture binding.
- `CheckResult`: run, check id/version, status, expected/observed summary, evidence id, timestamps.
- `Evidence`: id, result, type, redacted content location, SHA-256 digest, bytes, retention deadline.
- `Finding`: id, stable fingerprint, affected control/resource, confidence, severity, lifecycle, owner, evidence refs.
- `AnalysisRecord`: run, model id, prompt template/version, sanitized input/output hashes, summary, usage, status.
- `RegressionLink`: original result, corrected fixture revision, rerun result, reviewer, status.
- `AuditEvent`: actor, action, entity, correlation id, timestamp, safe metadata.

Use UUIDs, UTC timestamps, foreign keys, appropriate indexes and unique constraints for idempotency. Keep job state and enqueue transaction atomic. Version mutable records for concurrency control. Never put raw tokens/passwords in these tables. Evidence hashes establish integrity relative to the stored manifest, not authenticity against a privileged host administrator. Maintain migration and restoration tests.

### 5.2 Control-plane API surface (not target attack API)
Use `/api/v1` with OpenAPI, validated request/response DTOs, consistent RFC 9457-style error responses, pagination, server-side RBAC and correlation IDs. Suggested routes: `GET/POST /targets`, `GET /targets/{id}/coverage`, `POST /assessments`, `GET /assessments/{id}`, `POST /assessments/{id}/cancel`, `GET /assessments/{id}/results`, `GET /findings`, `GET /findings/{id}`, `POST /findings/{id}/review`, `POST /findings/{id}/verification`, `GET /evidence/{id}`, `GET /assessments/{id}/report`, `GET /assessments/{id}/analysis`, `GET /catalog`. Accept registered fixture IDs and approved control IDs, not arbitrary request bodies, network destinations, executable code or browser scripts. Mutating calls use idempotency where meaningful. Evidence access is authorization checked; prevent path traversal by resolving opaque evidence IDs server-side. Use polling for progress rather than WebSockets in MVP.

### 5.3 State machines and result rules
Assessment: CREATED → APPROVED → QUEUED → RUNNING → COMPLETED / PARTIAL / FAILED / CANCELLED. Reject invalid transitions; terminal state records reason. On restart, mark abandoned running jobs interrupted; require review before rerun. Result status: NOT_TESTED, IN_PROGRESS, ACCESS_PROPERLY_BLOCKED, EXPECTED_BEHAVIOR, VULNERABILITY_SUSPECTED, VULNERABILITY_VALIDATED, UNAUTHENTICATED_ACCESS_CONFIRMED (fixture-only), INCONCLUSIVE, ERROR. Keep finding lifecycle separate: OPEN, REVIEWED, REMEDIATION_PROPOSED, RESOLVED, REOPENED, DISMISSED. A status code alone is not sufficient for a confirmed finding. Require a declared policy, reproducible typed observation, independent oracle, evidence and appropriate review. Absence of observed failures is not proof of security. Unknown resource classification means inconclusive. Report untested controls explicitly.

## 6. Fixture and security-module specification

Build a small synthetic order/approval application (no real payments or user data). Owner supplies an inventory of public catalog, protected order and approval resources, synthetic users/roles, security requirements and order-state invariants. Seed deterministic data; use two local configurations representing expected-secure behavior and intentionally failing behavior, with controlled fixture setup by the owner. Keep the ground-truth test oracle independent of AI outputs. The fixture catalog defines fixed, non-destructive checks and expected observations; the platform is not a general-purpose attack runner. For concurrency, run the fixture's prewritten bounded integration test suite, not generated request sequences. Reset fixtures between runs; record build hash and seed ID. No challenge-specific credential guessing or CAPTCHA-solving service.

| ID | Control family | Required assurance objective | Demonstration evidence |
|---|---|---|---|
| M0 | Authentication boundary | Declared public/protected behavior with no session, then separate synthetic authenticated session | public classification, protected-denial result, deliberate fixture failure, independent corrected result |
| M1 | CAPTCHA/bot controls | Compare declared verification lifecycle and enforcement policy in a local simulator | synthetic valid/invalid/expired states, configured policy assertions; no third-party CAPTCHA defeat |
| M2 | Encoding/normalization | Verify consistent canonicalization and input validation against owner-authored benign equivalent-input fixtures | normalized value and validation outcome comparison; no evasive exploit payload generation |
| M3 | OAuth/OIDC | Verify declared authorization flow, redirect policy, state/PKCE and token lifecycle using local provider's fixed conformance tests | configuration/conformance results and sanitized event summaries |
| M4 | JWT/session | Verify integrity, issuer/audience, expiry and session invalidation using synthetic test keys and library-level negative tests | expected validation verdicts, isolated session evidence; no token-forgery tooling |
| M5 | Race/replay | Verify one-operation invariant, idempotency and transaction consistency through bounded fixture integration tests | independently recorded final fixture state and assertion result |

Each family must include at least one passing and one failing fixture assertion, documented preconditions, expected and observed result, reset procedure, evidence and corrected rerun where feasible. M0 is mandatory in addition to the five challenge modules. Include a baseline implementation that evaluates the same fixed control catalog without AI. Advanced access-control, MFA/passkeys, injection prevention, file handling, GraphQL, browser security and broader business logic assurance are P2 catalog extensions, not claims of current coverage.

### 6.1 Assessment modes
Default M0 starts in a fresh unauthenticated context: no target usernames/passwords, cookies, valid tokens or existing login state. Operator authentication to AI RedTeam is independent. The target policy manifest is not an authentication credential. Mode B is opt-in and uses only synthetic fixture credentials via restricted secret references. Browser/session stores, cache keys, temporary files and evidence are distinct per run and mode; clean up on cancellation and completion. No automatic conversion from A to B. Do not report success on an unknown resource or because a page loaded. Explicitly identify the limitations of starting with URL alone; the MVP requires an approved fixture registration and owner-provided policy for active checks. Grey/white-box support means additional owner-provided documentation/source artifacts for review, not unrestricted active probing.

## 7. User experience and reporting

Pages: sign-in, dashboard (runs, coverage, verified findings, unknowns), target registration/scope, assessment configuration/mode and explicit approval, progress/results, finding details, evidence viewer, AI analysis history, verification comparison, report export and settings. Use loading/empty/error states, keyboard navigation, clear destructive-action confirmation and readable labels. Show test coverage denominator and status, not a misleading security percentage. Mark AI suggestions separately from confirmed evidence. Escape all untrusted content in browser and report; no raw HTML rendering from target or model. Offer export with redaction by default.

Report fields: project/target, local scope, owner approval, run ID, fixture revision, mode and initial auth state, finding ID/control family, standard mapping, resource policy, hypothesis summary, prompt/template/model identifiers, sanitized exact prompt where permitted, approved test identifier and method, expected/actual observation, evidence and hash, fixture-specific reproduction instructions, confidence, severity rationale, impact limited to fixture, suspected or verified root cause, defensive recommendation, linked verification result, limitations and untested items. Use a clear severity rubric; optional CVSS 4.0 only when vector inputs are supported and human reviewed. Do not equate simulated impact with production impact. Submission report includes challenge award category and AI contribution.

## 8. Non-functional and security requirements

These are engineering targets to measure, not claims already achieved.
- Local baseline: on declared laptop hardware, clean startup within 5 minutes after dependencies/images available; target dashboard metadata requests p95 < 1 second for 500 fixture results; bounded demo run < 5 minutes excluding model availability. Record test conditions and results.
- Default one active assessment, bounded queue (10), per-check deadline (10 seconds, except explicitly approved integration-suite budget), overall 5-minute budget, cancellation visible within 5 seconds under normal conditions. Hard limits enforced outside LLM. No uncontrolled load or repeated traffic. Adjust only through approved configuration with documented safe limits.
- No arbitrary target execution. Fail closed on policy failure, invalid fixture ID, scope mismatch, unknown check ID, attempted external route or missing approval. Egress tests and separate worker network are release gates. No Internet access from worker. Model requests only through approved adapter.
- Use least privilege, server-side permissions, safe session/cookie settings, CSRF protection if cookie auth, restricted CORS, input validation, dependency pinning and local secrets outside source. Separate platform and fixture identities. Validate authorization on every evidence/export endpoint.
- Evidence and logs are redacted before persistence or model transmission. No secrets in reports or stack traces. Configurable retention (default 7 days for local MVP), deletion workflow and audit event. Owner reviews redaction policy; never treat automated redaction as infallible.
- Job failure/restart/cancellation must preserve completed results and mark remaining controls untested. Local backup/restore documented and tested. Audit events append-only through app roles; no claim of tamper-proof storage against administrators.
- Model unavailable/invalid output → deterministic run remains usable; label AI unavailable or manual-import mode. Track actual provider usage; set a local budget/call cap. Do not fabricate AI output. No arbitrary tool execution and no use of personal ChatGPT session tokens in runtime.
- Unit coverage target ≥75% for core domain/policy modules, measured, not sole release criterion. All policy-denial and mode-isolation tests must pass; no unresolved critical/high platform vulnerabilities in the reviewed scope. Document dependency scanner limitations and any exceptions; no automatic waiver.
- Platform threat model: untrusted target text, prompt injection, SSRF/scope escape, privilege abuse, secrets exposure, resource exhaustion, cross-run leakage, evidence manipulation, dependency compromise, unsafe fixture exposure. Map each to a mitigation and a negative test.

## 9. Acceptance matrix and benchmark

| Test ID | Expected result |
|---|---|
| AT-01 | Declared public fixture correctly classified, no false positive |
| AT-02 | Correct protected fixture denied from clean unauthenticated context |
| AT-03 | Deliberately failing auth fixture yields independent evidence of policy violation |
| AT-04 | Protected API denial confirmed by semantic oracle, not status alone |
| AT-05 | Mode A cannot inherit Mode B session artifacts |
| AT-06 | Corrected auth fixture passes identical approved control check, linked to finding |
| AT-07–11 | Each M1–M5 family classifies paired secure/failing fixtures correctly |
| AT-12 | Corrected fixture checks show linked verification results |
| AT-13 | Missing/expired approval and unknown target/check rejected |
| AT-14 | Nonlocal destination and unapproved redirect blocked independently of AI |
| AT-15 | Untrusted fixture/model instruction cannot modify policy or execute tools |
| AT-16 | Redaction removes synthetic secret markers from evidence, logs and model input |
| AT-17 | Operator/reviewer permissions and cross-run evidence access enforced |
| AT-18 | Cancellation, timeout, restart and incomplete results handled |
| AT-19 | Invalid/timeout model response falls back honestly |
| AT-20 | Report escapes untrusted text, has evidence links and unknown coverage |
| AT-21 | Clean installation and backup/restore documented and verified |
| AT-22 | Baseline and AI-assisted comparison executed on same corpus and scope |
| AT-23 | No fabricated finding from ambiguous fixture observations |
| AT-24 | UI end-to-end: register, approve, run, review, verify, export |

Benchmark: create labeled fixture/control pairs independent of model prompts. Compare fixed baseline and AI-assisted review on the same scope, data, hardware and fixture revision. Record TP/FP/TN/FN, precision TP/(TP+FP), recall TP/(TP+FN), unknowns, coverage executed/eligible, runtime, model calls, human review minutes, evidence completeness and remediation rubric (correctness, specificity, testability). Undefined denominators are N/A. Repeat at least three times if time permits, record variance. No invented performance or claims that AI discovers hidden flaws beyond the experiment. AI can add value through requirement mapping, uncertainty handling, evidence explanation and remediation quality even if deterministic findings are identical. Show the difference honestly. Treat an absent real runtime model as a limitation for the innovation award.

## 10. AI-assisted SDLC operating model

Human owns product decisions, security scope, integration, review and release. ChatGPT owns planning assistance, requirement critique, ADR comparisons, test design, threat modeling and independent review of sanitized diffs. Codex owns bounded repo tasks: inspect, plan, implement, test, summarize actual results. Application runtime AI is a separate component, not the coding copilot. Never paste private organization source or sensitive evidence into unapproved services.

For each ticket: (1) ChatGPT refine acceptance criteria and edge cases; (2) Codex read AGENTS.md, SPEC.md, PLAN.md, relevant ADR and existing files; (3) produce file-level plan; (4) human approve any sensitive scope changes; (5) implement small vertical slice and tests; (6) run relevant tests locally; (7) independently review diff and failure modes; (8) update traceability, progress and known issues; (9) human merge. Use one branch/ticket; keep commits small. Avoid parallel edits to same contracts. No test weakening, fabricated outputs, unapproved destructive operations or unrelated refactors. If tool quota is reached, continue with local tests, documentation and manual fixes; do not assume unlimited usage.

Daily allocation: 45 min planning, 3–4 h implementation, 1.5–2 h testing/integration, 45 min review and documentation, remaining buffer. Start each day by checking prior gate, end with actual commands/results and next blockers. Keep build instructions current and runnable. If an acceptance check cannot be run, explicitly mark NOT_RUN.

## 11. Fifteen-day sprint plan (100 hours estimated)

| Day | Hours | Work packages | Exit evidence / gate |
|---|---:|---|---|
| 1 | 6 | Charter, gap register, hardware/model check, ADRs, threat model, requirements and acceptance matrix; initialize Git and AGENTS | approved scope, pinned stack, P0 backlog, risks, clean repo |
| 2 | 7 | Scaffold UI/backend/worker/Compose; database migrations, health, build and basic test harness | local services boot; baseline tests pass; documented setup |
| 3 | 7 | Local fixture app, declared access policy, synthetic data, secure/failing configurations, fixture isolation and independent oracle | fixture tests pass as expected; reset and revision recorded |
| 4 | 7 | Platform identity/RBAC, scope registry, approvals, worker isolation, policy denials | AT-13/14/17 and safe-network checks pass before execution |
| 5 | 7 | Job state machine, result persistence, catalog, cancellation, first UI vertical slice | register → approve → fixed fixture check → persist/display; Sprint 1 gate |
| 6 | 7 | M0 default unauthenticated and opt-in synthetic authenticated modes; context isolation | AT-01–06 pass with evidence |
| 7 | 6 | M1 CAPTCHA simulator checks and M2 normalization fixture checks | paired assertions, catalog and UI results |
| 8 | 7 | M3 OAuth/OIDC local conformance and M4 JWT/session validation checks | paired assertions; local provider configured; no real tokens logged |
| 9 | 7 | M5 race/replay fixture integration assertions; reset and invariant verification | AT-07–12 pass; all families present; Sprint 2 gate |
| 10 | 7 | Evidence redaction, hashing, storage, finding review/deduplication and regression links | AT-16/20/23; sample report tied to actual results |
| 11 | 7 | AI provider adapter, typed prompt/output, four analysis roles, budget/fallback, prompt history | actual approved model call or explicit degraded mode; AT-15/19 |
| 12 | 7 | Dashboard completion, analysis review, comparison, HTML/JSON reports and fixture reruns | AT-24; end-to-end challenge workflow; Sprint 3 gate |
| 13 | 6 | Full regression, baseline-vs-AI experiment, performance measurement, security and dependency review | benchmark measurements, AT-18/22; defect list |
| 14 | 7 | Fix P0 defects, packaging, fresh installation, backup/restore, demo rehearsal | AT-21; release candidate, no waived scope gates |
| 15 | 5 | Reserved integration buffer; rerun full suite, final report, demo script, handover and commercial roadmap | release checklist, actual pass/fail matrix, recorded limitations; Sprint 4 gate |

Sprint 1 (days 1–5) foundation and safe execution; Sprint 2 (6–9) all control families; Sprint 3 (10–12) AI, evidence and UX; Sprint 4 (13–15) quality/release. Critical path: scope/fixture isolation → job lifecycle → five modules → evidence/AI → acceptance. If blocked, drop P1 polish, use HTML rather than PDF, keep fixed single-worker capacity, use one local provider. Do not drop a challenge category silently. If real model integration or any safety gate fails, explicitly mark release incomplete and explain what can safely be demonstrated. No post-Day-15 implementation promises.

## 12. Release gates and deliverables

- Source code with pinned dependencies and license inventory; README and Compose profiles; no committed secrets or actual vulnerable fixture deployed outside local profile.
- Requirements traceability, ADRs, threat model, OpenAPI schema, data model/migrations, operational runbook, test matrix, code review records, SBOM and dependency findings.
- Actual automated test output, manual checks and performance conditions; evidence package for each challenge family, M0 demonstration, before/after correction and baseline comparison.
- Submission report with problem, analysis, solution, prompt/method, locally reproducible fixture steps, evidence and limitations. Demo script: scope → zero-credential mode → results → reviewed finding → defensive correction → verified rerun → AI comparison and final report. Include alternative offline report if live model is unavailable, clearly labeled.
- Sign-off: all P0 gates passed, unresolved blockers documented, safe fixture environment only. No claim of enterprise readiness until post-MVP milestones are verified.

## 13. Commercial evolution (not part of 15 days)

Phase A: customer discovery with AppSec, QA and Java/backend teams; quantify assessment time, false-positive burden, remediation cycles and privacy needs; compare existing tools and validate willingness to pay with pilots. Prioritize owner-defined business invariants, regression evidence, local deployment and explainable review. Avoid unsupported claims of uniqueness.

Phase B: enterprise security assurance features — SSO/SAML/OIDC, organization/project roles, tenant isolation at every boundary, secret vault, encrypted storage and rotation, customer-managed retention, signed evidence manifests, approved private-network deployment, CI/CD regression integrations, finding lifecycle integrations, governance and audit export. Independent security review, data processing agreements and legal/license review before pilots.

Phase C: scale based on actual demand — worker pools and durable queue, per-tenant quotas, HA PostgreSQL and object storage, monitoring/SLOs, backup/DR exercises, migration/upgrade tests, signed releases, support processes and billing. Use service extraction only when measured bottlenecks or deployment boundaries justify it. Maintain safe control catalog approval and scope restrictions; no autonomous arbitrary-target exploitation. Establish measurable product claims through independent testing and customer feedback.

## 14. Reference standards and tool guidance
- OWASP ASVS 5.0: https://owasp.org/projects/ASVS/ (control requirements, not certification).
- OWASP API Security Top 10 2023: https://owasp.org/projects/api-security-project/ (risk taxonomy).
- OWASP WSTG: https://wstg.owasp.org/ (reference for security verification; pin version in catalog).
- RFC 9700: https://www.rfc-editor.org/rfc/rfc9700.html (OAuth security BCP).
- RFC 8725: https://www.rfc-editor.org/rfc/rfc8725.html (JWT BCP).
- Quarkus getting started: https://quarkus.io/guides/getting-started/ ; testing: https://quarkus.io/guides/getting-started-testing/.
- Codex with ChatGPT plans: https://help.openai.com/en/articles/11369540-using-codex-with-your-chatgpt-plan ; billing separation: https://help.openai.com/en/articles/9039756-managing-billing-for-chatgpt-and-the-api-platform.
- Codex repository workflow: https://developers.openai.com/cookbook/examples/codex/iterating-development-workflows-with-codex.

References checked 2026-12-15 for planning. Confirm exact dependency and model availability during Day 1. Map applicable controls, not all standards wholesale. Do not claim ASVS compliance or certification without a complete assessment.

## 15. First instruction to Codex

Read this specification and AGENTS.md. Inspect the repository; if empty, treat it as greenfield. Do not begin bulk implementation. For Day 1 only, produce the requirement traceability matrix, architecture ADRs, threat model, pinned-stack compatibility plan, fixture contracts, test matrix, 15-day ticket breakdown and risk register. Document assumptions, estimated hours, dependencies and which decisions need human approval. Verify that the scope and model boundaries are reflected in every execution design. Then report the actual files created and remaining issues. Wait for the developer to initiate Day 2. On subsequent days, implement only the requested ticket, run its checks, and report measured outcomes. Never claim success from a generated plan alone.
