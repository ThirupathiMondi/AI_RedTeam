# Day 02 regression validation

22 December 2026 IST · Independent QA · D02 only

**PASS for the Day 02 scaffold.** No confirmed regression or remaining mandatory D02 blocker. This assessment does not authorize merge, release or the next day.

| Suite | Distinct executed | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|
| Day 01 documentation | 14 | 14 | 0 | 0 |
| Java unit and integration | 9 | 9 | 0 | 0 |
| Session script | 31 | 31 | 0 | 0 |
| Playwright | 12 | 12 | 0 | 0 |
| **Total** | **66** | **66** | **0** | **0** |

Final outcomes count each case once. Session cases comprise the real rendered baseline, reordered event, 17 denied variants and 12 cleanup cases. Build repeats, retries, SQL assertions and integrated smoke steps are excluded from totals. Zero identified D01/D02 suite cases unexecuted. All 24 AT and eight N product gates remain NOT_RUN because the scaffold lacks the full workflows and release environment. No approved active checks, populated upgrade, backup restore, external scans or fresh-machine provisioning were attempted.

## Evidence and scope

The initial working tree was clean at `45a5435627089444631b4704d8822243d25eb0da`. A sandbox ownership check blocked plain Git. With the per-command prefix `git -c safe.directory=C:/Users/thiru/AI_RedTeam`, I ran `status --short`, `rev-parse HEAD` and `diff --name-only 95485da HEAD`. Only README, PLAN, limitations, traceability and the resolution report changed since the tested correction. Host `git status --short` was clean after the first build. `git diff --check 95485da HEAD` produced no diagnostics. The sole QA edit is this report.

Basis was SPEC §10, PLAN D02, ADR-001–004, README, traceability, fixture contracts, risks, limitations, implementation status, defect investigation and resolution. The independent review was unavailable as a separate artifact. I used the investigation's transcription of its 16 findings plus the two investigation additions. The standalone defensive checkpoint covers another tool. Original review completeness cannot be independently attested.

## Command record

Commands ran from the repository root unless indicated. Output filters omitted from build commands below. No external target or assessment fixture was contacted.

- `python -B scripts/check_day1_docs.py` passed with 20 FR, 24 AT, eight supplemental gates, 213 links and 100 planned hours. `python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v` reported one sandbox error in 14 tests. Only the summary was retained. The host rerun without `-v` passed 14/14. The cause of the initial error is unconfirmed.
- `java -version`, `node -v`, `docker compose version`, `docker info --format '{{.ServerVersion}}'` and `docker context show` identified Temurin 21.0.13.1, Node 26.13.1, Compose 5.8.1, Engine 29.10.2 and desktop-linux. Docker was unavailable in the sandbox. The host lacked pwsh on PATH, so initial script invocations did not start.
- In frontend, `npm.cmd ci --ignore-scripts --no-audit --no-fund --no-update-notifier --registry=https://registry.npmjs.org/ --offline` installed 143 packages. `npm.cmd --offline run lint` showed no errors. `npm.cmd --offline run build` completed TypeScript and Vite 8.4.4 production bundling.
- `.\mvnw.cmd -B -ntp -C -o clean verify` succeeded in 40.024 s. BuildBaselineTest 3, ContractTest 1, UiBundleTest 2 and BackendHealthIT 3 passed. No skips or failures. `jdeps --print-module-deps worker/target/worker.jar` returned java.base. `jar tf worker/target/worker.jar` listed only IdleWorker.class as code.

I downloaded portable PowerShell 7.6.9 win-x64 from the official GitHub release, verified SHA-256 against its release asset digest and extracted it under the host temporary directory. The ZIP and extracted files may remain. An early build launch during extraction failed to load System.Xml.ReaderWriter. The following commands used the completed extraction.

```powershell
$ps="$env:TEMP\d02qa769\pwsh.exe"
& $ps -NoProfile -File scripts/test-day2-session.ps1
& $ps -NoProfile -File scripts/build-day2.ps1 -Offline
& $ps -NoProfile -File scripts/verify-day2.ps1
```

All exited 0. Session stop and disposal warnings were deliberately simulated. The second clean build passed frontend lint, type checking, bundling, all nine Java tests and both worker checks. Maven took 42.188 s. The verifier ran `npm.cmd --offline --no-update-notifier test` in frontend. All 12 browser tests passed in 12.1 s with a nonfatal NO_COLOR warning.

## Mandatory acceptance

| SPEC §10 and PLAN D02 | Status and evidence |
|---|---|
| Repeated clean builds | PASS. Two offline clean reactor builds with locked frontend installs. |
| Nonzero baseline tests | PASS. Both Java suites discovered tests twice. Day 01 checks remain green on host. |
| Empty database and restart | PASS. Verifier required an empty schema, two applied migrations, unchanged database identity and V1/V2 history after restart. Final validation applied zero. Persistence covers schema and migration history. Label inserts roll back. |
| Local startup and health | PASS. Ready in 38.930 s including migration and restart. Packaged backend served health, live and ready. Overridden bind rejected. |
| Loopback UI | PASS. Sole backend listener verified at 127.0.0.1 port 8080. Live rendering, focus restoration, refresh recovery and simulated error states passed. |
| Idle worker isolation | PASS. Private DB, network disabled for worker, no mounts or ports, all capabilities dropped, non-root read-only worker, dispatch false and unexpected arguments rejected. |
| Setup documented | PASS. README lists dependencies, ordered commands and cleanup. Host required portable PowerShell. |

No mandatory criterion was removed or relaxed in the reviewed scope. No policy bypass was used. The filtered verifier tail shows post-restart results directly. Earlier stages are evidenced by successful completion of the script's mandatory checks.

## Finding disposition

| ID | Independent observation |
|---|---|
| D2-01 | Corrected. Implementation tracked and clean at the identified revision. Human merge remains separate. |
| D2-02 | Corrected. Resolution and RN-16/18/19 identify the tested code and limits. Git confirms documentation-only follow-up. |
| D2-03 | Corrected for inventory only. Fixture contract and R07 agree on approval and reserve execution authority. |
| D2-04 | Passed. Policy precedes build and startup. Real Compose model accepted, 17 data mutations rejected using a Docker double. Live isolation independently checked by verifier. |
| D2-05 | Passed. Nine malformed or inconsistent readiness responses remained unconfirmed. Synthetic 503 DOWN, invalid response recovery and live rendering passed. |
| D2-06 | Passed bundle freshness, input changes, additions, removals and packaged UI serving. No separate missing-dist mutation rerun. |
| D2-07 | Inconclusive. Local pins and cached resolution do not establish full provenance or licensing. |
| D2-08 | Open. Test discovery, classpath separation and worker packaging have checks. No comprehensive module ownership or coverage enforcement. |
| D2-09 | Open. Bootstrap creates migration_owner without an append-only app role. V1 checks JSON object type only. V2 addresses labels. No app writer exercised. |
| D2-10 | Open. Worker argument rejection and migration failures retain plain text. Backend startup checks cannot establish redaction across all sinks. |
| D2-11 | Passed. Twelve simulated cleanup paths passed. Real teardown removed both containers, network and volume. |
| D2-12 | Open. ADR-002 still calls the harness undecided despite standalone Jupiter, Java HTTP, Compose and installed Chrome configuration. |
| D2-13 | Passed current contract and live success responses. ContractTest requires status and checks, item fields and both 200/503 schemas on three GET routes. No independent schema mutation or forced live outage. |
| D2-14 | Inconclusive. No sustained capacity or restore measurement. |
| D2-15 | Unexecuted. No authorized active fixture or identity workflow. |
| D2-16 | Unexecuted. No approved model runtime or budget. |
| D2-17 | Passed. Valid labels accepted and ten blank action/entity variants rejected by PostgreSQL, including tabs and mixed whitespace. |
| D2-18 | Residual housekeeping risk. README documents retained image tags. Cleanup does not bound their accumulation. |

Open items remain tracked risks outside the seven scaffold criteria. No waiver inferred. Human review and merge remain separate. D03 was not started.

**PASS — All applicable mandatory acceptance criteria are verified and no blocking defects remain.**
