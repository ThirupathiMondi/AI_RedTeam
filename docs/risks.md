# Risk, assumption and decision register

Day 1 · All items open unless explicitly resolved · [Measurements](known-limitations.md) · [Plan](PLAN.md)

Likelihood and impact are planning judgments. H means high, M medium and L low. Owner means the human product or environment owner. Developer owns implementation and evidence. A due day identifies the last gate before the dependency is used.

| ID | Likelihood / impact | Gap, trigger or external dependency | Response and decision owner | Due and closure evidence |
|---|---|---|---|---|
| R01 | H/H | 7.36 GiB usable RAM, limited free memory, 19.4 GiB free disk and no working WSL/Docker baseline | Environment owner verifies virtualization, vendor minimums and storage or supplies a suitable approved local machine. Developer measures selective services and lighter local identity if approved. Never bypass network isolation | D02 · recorded preflight, boot and resource headroom |
| R02 | H/H | Docker Desktop eligibility, registry access, source handling, licensing and image notices unknown | Organization owner confirms entitlement and approved sources, data rules and significant terms. No install, external sharing or exception on assumption | D02 · recorded policy decision and reviewed distribution inventory |
| R03 | H/M | Supported Quarkus BOM conflicts with JUnit 5-only interpretation | Owner chooses isolated JUnit 5 core plus BOM integration tests or external JUnit 5 harness per ADR-002. Developer proves discovery and coverage | D02 · decision, resolved tree and test counts |
| R04 | H/M | Installed Java and npm differ from pins. Maven wrapper, image digests and lockfile absent | Developer verifies checksums, pins plugins and reconciles versions in approved environment. No silent upgrades or floating images | D02 · effective versions, lock and repeat build |
| R05 | M/H | Local IdP footprint and separate platform/fixture realms may exceed resources | Developer measures memory and issuer segregation. Owner confirms lightweight local option if required. Do not share sessions or weaken M3 | D04 and D08 · login and conformance evidence |
| R06 | H/H | Reviewer described as read-only and as finding approver. Approval authority and scope evidence need confirmation | Owner confirms permission matrix, approver identities and attestation workflow. Default reviewer cannot mutate. Distinct grant for finding decisions only if approved | D04 · signed role matrix and AT-17 |
| R07 | M/H | Missing owner inventory, unreviewed checks, unreliable seed/reset or oracle based on profile label | Fixture owner freezes resource policy, corpus, revisions, safe adapters and independent labels. Reject ambiguous or incomplete work | D03 and D09 · reviewed contracts and repeated reset receipts |
| R08 | M/H | Network or container defaults accidentally expose worker or fixture | Developer verifies effective policies, deny sinks, peer identity and artifact separation. Stop dispatch on any unknown | D04 and D15 · AT-13/14/17 and N-03 |
| R09 | H/H | No approved runtime model, license, budget or data-sharing policy. Local memory pressure | Owner selects an approved local model and caps or approves an alternative separately. Default off, zero spend. Manual sanitized import is degraded. Missing runtime leaves release incomplete | D11 and D13 · approved provider record, usage and AT-22 |
| R10 | M/H | Redaction gaps, privileged host tampering, backups retaining expired data | Owner reviews allowlist, retention and backup access. Developer tests markers, hashes, purge and restoration. Host administrator remains trusted | D10 and D14 · AT-16/21 and N-04 |
| R11 | M/H | Queue recovery, cancellation, bounded M5 duration or delayed evidence work undermines earlier gates | Developer introduces minimum sanitized evidence by D05 and regression links by D06. Keep 10 s unless owner approves bounded suite exception. Reject late results | D05–D13 · timed limits, AT-06/12/18 |
| R12 | H/M | One developer, 100 hours, small corpus, model variance and tool quotas | Developer tracks actual time, removes P1, preserves every P0 gate and logs failed or unavailable checks. Use local tests if copilot quota ends | Daily and D15 · gate log, repeats, limitations and human review |
| R13 | M/H | Dependency drift or new advisory after metadata review, incomplete scanner visibility | Developer reviews transitive notices, affected versions, secrets, SBOM, scanner scope and update dates. Owner reviews exceptions. No unresolved critical/high issues | D02 and D13–15 · build provenance and reviewed scan results |
| R14 | M/M | Exact prompt disclosure, award category, evidence retention exceptions and release decision belong to owner | Confirm disclosure limits before report generation. Withhold prohibited text, state gap and include permitted method log. No inferred sign-off | D12 and D15 · approved submission and release checklist |

## Working assumptions and approval boundaries

22 December 2026 · R07 inventory decision recorded in the [fixture contract](fixture-contracts.md#inventory-and-authority). Only the synthetic inventory was approved. Fixture implementation, reviewed builds, corpus labels, independent oracle checks, repeatable resets and execution authority remain separate gates.

- The written local-only charter governs planning. No individual target, fixture build, role grant, model, external provider, data transfer or release has been authorized by this document.
- One Java developer has 6–8 focused hours on typical days. The 16 GB target is a planning assumption. Actual host findings override assumptions. An unavailable runtime or host can leave a gate incomplete.
- Synthetic fixtures and a human owner/reviewer will be available by the named gates. Personal subscriptions are development tools only. No paid runtime service is necessary for deterministic execution.
- Adopt a seven-day evidence default, one worker and HTML/print output. Changes in security scope, sensitive source handling, licenses with significant implications, external data use, limit exceptions and release readiness need explicit human review. Maintain decision date, approver, scope and evidence reference without recording secrets.
- Repository bootstrap resolved the missing root instructions by mirroring the supplied copy. Future edits must keep both identical. The specification remains the authority.
