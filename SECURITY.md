# Development and assessment boundaries

The [master specification](docs/SPEC.md) governs every ticket. Only owner-attested, isolated local fixtures with synthetic data and reviewed, versioned catalog checks qualify for active verification. No production, client, public Internet or arbitrary destination tests. Unknown applications are limited to passive review of approved owner artifacts. URLs and imported metadata confer no authority.

- Keep the UI on loopback. Isolate worker, data and fixture networks. Deny external egress. Do not publish fixture or database ports, use privileged containers, host networking, Docker socket access from services or broad host mounts. Failing fixtures exist only in the dedicated local profile.
- Require current scoped approval, independent policy enforcement and matching fixture identity before any check. Stop on mismatch, timeout or unverifiable policy. Never substitute an Internet check for a local denial test.
- Mode A is clean by default. Mode B requires separate explicit consent and restricted synthetic secret references. Platform sign-in conveys no fixture session. Never guess credentials, solve challenges, generate exploits or accept model-authored requests, commands, scripts or navigation.
- Treat all fixture, imported and model data as untrusted. Sanitize before persistence or model use, escape at display, retain evidence for seven days by default and audit deletion. Never commit secrets, raw evidence, credentials, live exports or local backups. Keep only reviewed sanitized examples in reports.
- Human approval governs changes in scope, external providers or data sharing, significant license implications, exceptions and release. No personal subscription credentials for runtime AI. No raw organizational material in external tools.
- If a boundary fails, suspend dispatch, isolate affected local services, restrict evidence access and notify the owner privately with sanitized identifiers. Review exposure and any required rotation. Record the defect and rerun the relevant denial and isolation gates before resuming.

See the [threat model](docs/threat-model.md) and [acceptance gates](docs/test-matrix.md). These are design requirements. No control has passed implementation testing.
