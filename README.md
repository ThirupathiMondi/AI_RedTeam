# AI RedTeam

Day 1 · 17 December 2026 · Administrative review closed. Day 2 has not started.

AI RedTeam is a planned local security assurance MVP for a synthetic order and approval application. The demonstration will compare deterministic checks with AI-assisted review and follow one finding through a human-reviewed fix and an independently verified rerun.

**There is no runnable application yet.** No packages, services or fixtures are installed by this repository. Setup and baseline build commands belong to D02. The developer initiates that ticket after reviewing the [open prerequisites](docs/known-limitations.md).

| Start here | Use |
|---|---|
| [Master specification](docs/SPEC.md) · [Repository instructions](AGENTS.md) · [Security boundaries](SECURITY.md) | Authority, workflow and limits |
| [15-day plan](docs/PLAN.md) · [Traceability](docs/traceability.md) | Tickets, gates and expected evidence |
| [Architecture](docs/adr/ADR-001.md) · [Stack](docs/adr/ADR-002.md) · [Execution](docs/adr/ADR-003.md) · [Evidence and AI](docs/adr/ADR-004.md) | Decisions and trade-offs |
| [Threat model](docs/threat-model.md) · [Fixture contracts](docs/fixture-contracts.md) · [Test matrix](docs/test-matrix.md) | Controls, independent oracles and verification |
| [Risk register](docs/risks.md) · [Day 1 observations](docs/known-limitations.md) | Owner decisions, environment and actual validation |

The root instructions mirror the supplied [docs copy](docs/AGENTS.md). Keep them synchronized. No review or release approval is implied by the presence of these documents.

## Verify the Day 1 baseline

From the repository root in a full Git checkout, use Python 3.9 or later. No third-party packages are needed.

```powershell
git rev-parse HEAD
git status --short --branch
python -B scripts/check_day1_docs.py
python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v
```

The [original review](docs/reports/day-1-implementation-status.md) describes the earlier snapshot. See the [follow-up and owner decisions](docs/known-limitations.md) for the current handoff. Both commands check documentation only. No product case has run.
