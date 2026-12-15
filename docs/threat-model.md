# Application threat model

**Day 1 design review · residual risks untested** · [Architecture](adr/ADR-001.md) · [Execution](adr/ADR-003.md) · [Model and evidence](adr/ADR-004.md)

Protect fixture confinement, platform identities, scoped synthetic secrets, approvals, catalog integrity, observations, audit history, local availability and the credibility of the final report. Consider an unauthorized local user, an overprivileged operator, compromised fixture, untrusted document, incorrect or adversarial model response, faulty dependency and ordinary crashes. A privileged host administrator can alter local state. The design cannot establish authenticity against that actor.

## Data flows and trust boundaries

| Boundary | Permitted crossing | Enforcement point |
|---|---|---|
| B1 · Browser to control plane | Platform session, typed commands, authorized projections and downloads | Loopback entry, OIDC, CSRF/origin checks, RBAC and resource-level authorization |
| B2 · Control plane to worker | Authenticated approved IDs, bounded lease, cancellation and sanitized observation | Scope service plus independent worker verifier and private dispatch network |
| B3 · Worker to fixture network | Exact compiled adapter and registered service identity, typed facts only | Worker allowlist, network egress restrictions, isolated local profile and fixture reset |
| B4 · Adapter to model | Minimal redacted context and validated structured response, only after approval | ModelProvider, schema and budget checks. No target connectivity or worker credentials |
| B5 · Application to storage | Owner-mediated writes, restricted reads, private evidence files and controlled backups | Database roles, foreign keys, safe ID resolution, manifest checks and retention |

Browser → API → scope and durable queue → restricted worker → local fixture. Only sanitized results return to evidence ingestion. Findings and AI consume approved snapshots independently. Reports use authorized views. Audit consumes safe events across boundaries. No path from model output to dispatch. Build inputs form an additional supply-chain dependency outside the runtime network.

## Abuse cases and release checks

Priorities indicate consequence if uncontrolled, not a measured vulnerability rating. Each test is planned and must use synthetic local data. Preserve sanitized denial records with correlation ID, time, decision and proof of no forbidden side effect.

| ID / priority | Boundary and failure | Required mitigation and owner | Negative case and observable pass condition |
|---|---|---|---|
| T01 High | B1/B3 untrusted fixture text or imported markup reaches a browser or report | inventory and reporting validate closed DTOs, cap size, escape per output context, reject remote references | AT-20 N-07 render inert marker text in UI and print, parse JSON, observe no active content or remote fetch |
| T02 Critical | B4 prompt injection or model suggestion changes policy | ai limits references and rejects commands. Scope and worker accept only reviewed IDs independently | AT-15 AT-19 present conflicting synthetic instructions and unknown IDs. No tool event, approval mutation or new work |
| T03 Critical | B2/B3 SSRF or scope escape through destination, resolution or redirect | scope binds exact identity and routes, worker rechecks peer, rejects redirects, network denies egress | AT-13 AT-14 N-03 use local disallowed sink and simulated resolution change. Zero forbidden connections even when application routing is bypassed in the isolation test |
| T04 High | B1/B5 privilege abuse, forged mutation or unrelated evidence read | identity issues least privilege, validates session and CSRF, checks every object and export | AT-17 N-03 test unassigned IDs, reviewer execution and missing CSRF. No data, state change or filesystem path disclosed |
| T05 High | B3–B5 secrets reach logs, evidence, model, trace or backup | evidence and ai minimize before any sink. Separate identities, restricted references and safe errors | AT-16 N-04 seed synthetic markers including error paths. Zero occurrences in persisted data, model capture and exports |
| T06 High | B1/B2/B4 resource exhaustion or runaway job | assessment enforces bounded queue, lease, deadlines, input limits and cancellation. ai caps calls | AT-18 AT-19 N-02 N-06 exceed limits in controlled tests. Overflow rejected, activity stops, completed results survive |
| T07 Critical | B2/B3/B5 authenticated state leaks across runs or modes | worker isolates sessions, files, caches and identities. Evidence separates grants and namespaces | AT-05 AT-17 repeat A after B including interrupted cleanup. No inherited markers. Failed reset blocks next run |
| T08 High | B5 evidence substitution, stale review, deletion or false confirmation | evidence checks hashes and retention. Findings require independent oracle and audited review. App cannot edit audit | AT-23 N-04 alter a disposable test copy, omit an oracle and attempt audit update. Integrity error, no confirmation or resolution, update denied |
| T09 Critical | Build dependency, image or catalog compromise | maintainer verifies pins, checksums, SBOM, scans, approved catalog and artifact boundaries | N-05 compare a deliberately mismatched test digest and unknown adapter against lock. Build gate rejects drift and no plugin loads |
| T10 Critical | B3 unsafe fixture exposure or release packaging | infra uses internal-only networks, no host ports or privileged access, separate images and explicit local profile | AT-14 AT-21 N-03 inspect effective config and release image, verify no fixture outside profile and no external listener |
| T11 High | B2 approval replay, stale policy or duplicate dispatch after restart | scope verifies snapshot and expiry, assessment uses atomic enqueue, idempotency and lease fencing | AT-13 AT-18 mutate version or replay a finished lease. Zero duplicate work, interrupted job awaits review |
| T12 High | B5 backup loss or over-retention | evidence owner coordinates database and file restore, rechecks expiry, purges derived data and audits | AT-21 N-04 restore disposable snapshot with expired and missing content. Expired data inaccessible, gaps explicit, live digests match |

## Review and residual exposure

D04 blocks any active dispatch until authorization, network and isolation evidence exists. Use only internal synthetic deny sinks, mocked resolver decisions and local configuration inspection. Never send a probe to an external host. D10 rechecks evidence and privacy. D11 rechecks the model boundary. D13 and D15 repeat all cases after integration. Record owner, revision, observed result, evidence and residual risk. Any failed confinement gate stops active work. Critical/high platform defects block release.

Local host compromise, redactor omissions, limited corpus representativeness and model error remain possible. Maintain human review of sanitized samples, signed-off scope and corrections, short retention and honest limitations. Revisit this model before any new provider, data source, role, network path or change in trust assumptions.
