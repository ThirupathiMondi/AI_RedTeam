# Local fixture contract v1

**Inventory approved · implementation and execution approval pending** · SPEC §§5–6, 9 · D03, D06–09

## Inventory and authority

22 December 2026 · D2-03 / R07 · The project owner explicitly approved the synthetic `orders-local` inventory below in the Day 2 correction conversation. This covers the public catalog, a buyer's own order, decisions by the assigned approver, exclusion of unknown resources and the one-approval invariant within the isolated local boundary. No build, check execution, account grant, dispatch or start of D03 was approved. A changed inventory requires fresh owner review.

The only proposed active fixture is `orders-local`, a synthetic order and approval application. The owner sets the profile outside the assessment UI. No live payments, third-party CAPTCHA, real identities or production connectivity. The catalog is compiled and versioned. A manifest supplies declarations only. No method to execute imported examples, URLs or scripts exists in this design.

| Resource ID | Owner declaration | Mode A semantic expectation | Mode B semantic expectation |
|---|---|---|---|
| catalog | Public synthetic catalog | Public projection visible, no protected fields | Same projection |
| order | Protected order, synthetic buyer for own order | Denied, no order projection or change | Authorized buyer sees only seeded own order |
| approval | Protected decision, synthetic approver only | Denied, unchanged state | Buyer denied, assigned approver permitted only under invariant |
| undeclared | Unknown inventory entry | No dispatch, INCONCLUSIVE classification | Same, excluded with reason |

A and B are separate runs. B uses one explicitly selected synthetic role per context. Never import platform credentials or persist secret values. Owner inventory may name local route keys, policy versions and trust boundaries. Reject duplicate IDs, invalid enums and remote references. Conflicting declarations block activation. List unmapped inventory and unsupported OpenAPI operations as unknown. No auto-discovery.

## Closed records

| Record | Required fields and constraints |
|---|---|
| Owner manifest | schemaVersion=1, fixtureId, ownerAttestationId, revision, buildSha256, seedId, policyVersion, resources[] of resourceId, exposure, requiredRole or none, invariantId, routeKey. Bind only reviewed local catalog keys |
| Catalog entry | controlId, version, family, allowedModes, resourceIds, invariantId, observationSchemaVersion, approvedAdapterId, standardsRefs, maximumDuration. Immutable after review |
| Approved work | runId, approvalId, fixtureId, revision, seedId, policyHash, controlId/version, resourceId, mode, authorized role reference for B only, expiry, limits, correlationId. Select from snapshot, no arbitrary parameters |
| Observation | runId, resultId, check/version, resourceId, revision, buildSha256, seedId, mode, initialAuthState, expected, observed, oracleRef, resetReceipt, startedAt, finishedAt, evidenceId. Family-specific safe fields below |
| Oracle record | Independent caseId, invariantId, expected predicate, observed domain facts, source revision, assertion verdict and capture time. Store benchmark labels outside model context and execution inputs |
| Evidence manifest | Opaque evidenceId, resultId, approved check/version, revision, policyHash, seedId, UTC capture time, sanitized content type, byte count, SHA-256, retention deadline and redaction version |
| Regression | originalFindingId, originalResultId, correctedRevision, rerunResultId, reviewerId, review time, verification status. Compare like for like |

Use UUIDs for generated record IDs, stable catalog keys for declarations, UTC instants, lowercase 64-hex SHA-256 digests, typed enums and bounded collections. Reject extras, duplicates, bad references and incompatible schema versions. Secret references stay within the restricted B resolver. Omit secret material, raw response bodies, tokens, keys, cookies and free-form execution instructions from observations. Missing required facts invalidate confirmation.

## Paired cases

Each check below is version 1.0.0. All outcomes are **expected test data**, never measured observations. Secure and intentionally failing builds share policy, seed and approved method. The owner prepares fixed synthetic cases and freezes labels before analysis. The independent oracle reads fixture test records or domain state separately from the worker verdict. A profile name is never evidence.

| Family and control | Setup and fixed case | Secure expectation | Failing fixture expectation | Independent facts to retain | Tests |
|---|---|---|---|---|---|
| M0 · AUTH-01 | A starts empty, B separately approved with buyer or approver. Catalog, order and approval policy above | Public projection only in A, protected denial without state change. B matches role | A receives a synthetic protected projection contrary to declaration | Owner access decision, projection type, protected-data-present flag, state delta and initial context summary | AT-01–06 |
| M1 · BOT-01 | A, local simulator with fixed valid, invalid and expired lifecycle cases, synthetic clock | Only valid case satisfies verification | Expired case incorrectly marked eligible | Simulator event class, clock bucket, required decision and recorded eligibility | AT-07 |
| M2 · NORM-01 | A, owner-provided benign equivalent catalog labels and validation policy | Equivalent labels have identical canonical value and decision | One paired decision differs | Reference normalized label IDs, equality flags and validator verdicts | AT-08 |
| M3 · FLOW-01 | B, separate local fixture client and realm, provider's prewritten flow conformance suite | Redirect policy, state, PKCE and lifecycle assertions all conform | One owner-configured lifecycle assertion disagrees | Provider event categories, assertion IDs and expected/observed booleans only | AT-09 |
| M4 · SESSION-01 | B, synthetic keys and clock, fixed library validation suite | Integrity, issuer, audience, expiry and invalidation cases match reference verdicts | Invalidation case reports a session active after closure | Library verdict categories, clock bucket and independent session registry state | AT-10 |
| M5 · ONCE-01 | B approver, seeded pending order and fixed bounded fixture integration suite | One committed approval, consistent final state and one logical operation | Independent committed count disagrees with one-operation invariant | Before/after state, committed count, idempotency and transaction assertion IDs | AT-11 |

All families also require AT-12 where applicable, with AT-06 specifically covering M0. M1 has no external solving service. M2 contains benign fixture data only. M3 and M4 expose no token creation or manipulation interface. M5 runs only the owner's prewritten bounded suite. No generated traffic sequences. Use the ten-second check limit unless a reviewed suite budget is explicitly approved.

## Reset, verdict and correction

1. Owner selects the isolated local build. Verify identity, build digest, manifest version and approval. Begin each case with `seed-orders-v1`, one pending order, zero committed approvals, clean simulator and session state, reset clock and fresh synthetic role bindings. Reset all case-specific stores, including provider state for M3/M4. Record a reset receipt with counts and revision. Abort if any precondition differs.
2. Compare the typed observation and independent facts to the same declared predicate. Repeat a mismatch from a clean reset. Require authorized review and complete evidence before confirmation. On disagreement or missing policy use INCONCLUSIVE. Record ERROR for technical failure and NOT_TESTED for unexecuted cases. A deliberately failing fixture passes its acceptance test only if the expected violation is independently measured and classified.
3. Retain permitted redacted evidence. Destroy mode-specific temporary state on success, failure, timeout or cancellation and require fresh reset before another run. No automatic mode change or failing profile selection by AI.
4. Human reviews a defensive source change. Record a new build digest and approval. Rerun the same check version, policy, seed, role and mode, then link both evidence IDs and reviewer decision. Resolve only on a matching pass. A recurrence reopens the stable finding. An unrelated secure build alone is insufficient.

## Reference scope

Use [ASVS 5.0](https://owasp.org/projects/ASVS/) access and session requirements for M0/M4, [API Security Top 10 2023](https://owasp.org/projects/api-security-project/) authentication and sensitive business flow categories for M0/M1/M5, [WSTG 4.2](https://owasp.org/www-project-web-security-testing-guide/v42/) input validation and business logic for M2/M5, [RFC 9700](https://www.rfc-editor.org/rfc/rfc9700.html) for M3 and [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html) for M4. Review the exact applicable clause IDs when approving each catalog version. These are mappings for a limited fixture demonstration.
