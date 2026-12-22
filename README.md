# AI RedTeam

The owner approved the [Day 2 candidate](docs/reports/day-02-defect-resolution.md) for branch publication. The scaffold has no dispatch capability.

AI RedTeam is a planned local security assurance MVP for a synthetic order and approval application. The demonstration will compare deterministic checks with AI-assisted review and follow one finding through a human-reviewed fix and an independently verified rerun.

**The Day 2 scaffold serves a React health page and the [documented health endpoints](docs/api-contract.yaml) from one Quarkus listener on 127.0.0.1.** The [Compose project](infra/compose.yaml) verifies PostgreSQL migrations separately and runs a network-disabled Java worker. The UI reports backend health only. There is no job dispatch.

| Start here | Use |
|---|---|
| [Master specification](docs/SPEC.md) · [Repository instructions](AGENTS.md) · [Security boundaries](SECURITY.md) | Authority, workflow and limits |
| [15-day plan](docs/PLAN.md) · [Traceability](docs/traceability.md) | Tickets, gates and expected evidence |
| [Architecture](docs/adr/ADR-001.md) · [Stack](docs/adr/ADR-002.md) · [Execution](docs/adr/ADR-003.md) · [Evidence and AI](docs/adr/ADR-004.md) | Decisions and trade-offs |
| [Threat model](docs/threat-model.md) · [Fixture contracts](docs/fixture-contracts.md) · [Test matrix](docs/test-matrix.md) | Controls, independent oracles and verification |
| [Risk register](docs/risks.md) · [Verification record](docs/known-limitations.md) | Owner decisions, environment and actual validation |

The root instructions mirror the supplied [docs copy](docs/AGENTS.md). Keep them synchronized. No review or release approval is implied by the presence of these documents.

## Day 2 workstation readiness

- **Previously verified tools.** The [16–17 December 2026 workstation notes](docs/known-limitations.md) record Temurin JDK 21.0.13.1+2, Node.js 26.13.1, npm 11.20.0, WSL 3.0.5.0, Docker Server 29.10.2 and Compose 5.8.1. The Docker check confirmed connectivity only.
- **Capacity.** The owner approved the existing 8 GB workstation. The Day 2 smoke test covers startup only.
- **Test framework.** Both suites use Jupiter 5.14.4 under [ADR-002](docs/adr/ADR-002.md). The integration suite runs the packaged backend in a separate JVM.
- **Product checks.** All 32 [application checks](docs/test-matrix.md) remain `NOT_RUN` (AT-01–24 and N-01–08).

### Build and verify Day 2

Use PowerShell 7.2+ from the repository root on Windows with Temurin 21.0.13.1+2, Node 26.13.1, npm 11.20.0, Chrome and Docker Desktop running Linux amd64 containers. Select the local Desktop Linux engine and leave loopback port 8080 free. No global Maven installation is required. The first run uses the official npm registry, Maven Central and Docker Hub.

```powershell
pwsh -NoProfile -File scripts/build-day2.ps1
pwsh -NoProfile -File scripts/test-day2-session.ps1
pwsh -NoProfile -File scripts/verify-day2.ps1
```

The [build script](scripts/build-day2.ps1) installs from the lockfile, runs ESLint, type-checks and builds the UI, then runs Maven clean verification and checks the worker artifact. Add `-Offline` to repeat the build after the caches are populated. Expect six Surefire and three Failsafe tests. The Java reports are under `backend/target/surefire-reports/` and `backend/target/failsafe-reports/`. Maven packaging requires the generated UI and its input manifest. Run the full build after any UI changes. Verification checks the manifest against current inputs and compares served assets with the bundle.

The [session tests](scripts/test-day2-session.ps1) use Compose configuration data and doubles for unsafe variants and cleanup failures. The [verifier](scripts/verify-day2.ps1) checks the resolved Compose 5.8.1 model against the [reviewed policy](scripts/day2-session.ps1) before building or launching services. Unexpected fields or version drift require review. It uses a disposable project with per-run credentials, a private database, V1 and V2 migrations, label constraints, restart, repeat validation, worker isolation and headless Chrome. It stops its processes and removes its test volume on exit. Local image tags can remain. Use `-KeepRunning` to inspect the UI before cleanup.

### View the UI without the disposable database and worker

After verification, keep the generated `quarkus-app` directory intact. Start the packaged backend from the repository root.

```powershell
java -jar backend/runtime/target/quarkus-app/quarkus-run.jar
```

Open [the local health page](http://127.0.0.1:8080/). The combined, liveness and readiness routes are `/q/health`, `/q/health/live` and `/q/health/ready`. HTTP 200 with JSON status `UP` covers the running backend only. Stop it with Ctrl+C.

### Verify documentation only

From the repository root in a full Git checkout, use Python 3.9 or later. No third-party packages are needed.

```powershell
git rev-parse HEAD
git status --short --branch
python -B scripts/check_day1_docs.py
python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v
```

The Git commands identify the checkout. The Python commands check the [Day 1 documentation baseline](docs/reports/day-1-implementation-status.md) and run its 14 regression tests.
