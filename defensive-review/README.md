# Day 2: Offline defensive findings review

This standalone Java 21 CLI records manually supplied defensive findings, keeps only two constrained evidence fields and tracks remediation status across runs. It does not connect to a network, run a scan, run a target, or attempt to authenticate to anything. Run it from this directory.

```powershell
java DefensiveReview.java health
@('outcome=CONFIRMED','http_status=403') | Set-Content -Encoding ascii evidence.txt
java DefensiveReview.java add findings.csv ACCESS_CONTROL MEDIUM evidence.txt
java DefensiveReview.java list findings.csv
java DefensiveReview.java update findings.csv <id> IN_REVIEW
java DefensiveReview.java update findings.csv <id> RESOLVED
```

Replace the ID placeholder with the ID printed by add. Use OPEN to return an in-review or resolved finding to the backlog. Keep the journal in a private local directory, not in Git. This prototype has no multi-user access controls, retention service, immutable audit guarantee or production backup. Keep only synthetic data here pending production privacy review. Use a distinct evidence path and journal path.

Only outcome (CONFIRMED, INCONCLUSIVE, NOT_RECORDED) and http_status (100–599; absent becomes 0) survive the evidence projection. Unrecognized fields, including headers, bodies, URLs, and identifying data, are discarded and not echoed. The CLI does not delete or redact the original evidence file. Ambiguous or malformed accepted fields are rejected; the outcome is the reviewer's statement and is not inferred from HTTP status. Input must be UTF-8 text, bounded at 16 KiB.
