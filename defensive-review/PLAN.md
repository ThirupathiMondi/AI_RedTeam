# Defensive review plan after the independent Day 2 review

Date: 16 December 2026. This plan supersedes the next-step recommendation in the [Day 2 checkpoint](../docs/reports/day-2-defensive-checkpoint.md). It does not change the original project plan.

## Independent ChatGPT browser review (P02)

ChatGPT reviewed a sanitized summary of the checkpoint, not source code or raw evidence, and did not run tests.

- **CONDITIONAL GO** for the single-user, offline prototype with synthetic data only.
- **NO-GO** for shared or production use.
- Highest-priority gaps: operation-level authorization, journal integrity and recovery, and sufficient test evidence for safe input and export behavior.
- Scope adjustment: the reviewer recommended running the original application's 32 checks. Those are not the acceptance suite for this separate defensive module. They remain NOT_RUN and are not part of the work below. Define and run a separate defensive acceptance matrix instead.

## Revised implementation sequence (P07)

| Order | Planned work | Acceptance evidence required |
| --- | --- | --- |
| 1 | Harden the offline evidence importer. Use strict UTF-8 decoding. Validate accepted fields and preserve the distinction between an imported observation and an explicit reviewer decision. | Reject malformed UTF-8, over-limit input, malformed or duplicate accepted keys, invalid enum values and HTTP status outside 100-599. Confirm the exact 16 KiB boundary and optional-field defaults. Synthetic discarded-field markers must not appear in the journal, stdout, stderr or later export. A status code alone never confirms or resolves a finding. Every rejected import leaves the journal unchanged. |
| 2 | Specify journal durability and failure handling. No continuation on a corrupted or partially written journal without a documented recovery decision. | Synthetic tests cover truncated rows, corrupt rows, invalid transition sequences, interrupted write and restart, and preservation of prior valid records. Prove that rejection does not append a new event. Recheck existing add/list/update and state-machine behavior. |
| 3 | Design and test authorization at the service boundary before adding a UI. Access decisions must come from a trusted identity, not a client-provided role or the current local CSV. | Default deny. A reviewer may view, import and transition; a read-only role may view but cannot import or transition. Export is denied unless explicitly granted. Test every allowed and denied operation directly at the service boundary using synthetic identities and records. Denials leave the journal unchanged. Keep the current CLI offline and single-user. |
| 4 | Verify the release criteria for shared use. | Allowlisted export fields only; controlled audit access; documented retention and deletion; restore from a synthetic backup and compare results. Run build, startup, restart and applicable migration/rollback checks. Require explicit human approval before exposing any shared interface. |

## Next gate

Next up: P03 investigation for steps 1 and 2, then P04 fixes, P05 regression checks and P06 independent gate review. Capture the baseline revision, commands and outcomes. No new tests in this plan have been run; no code was changed by this review.
