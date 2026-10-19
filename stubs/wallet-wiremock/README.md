# Wallet Service stub (WireMock)

Stands in for the external Wallet Service: `/wallet/v1` (existing API) and `/wallet/v2` (proposed
holds). The same `mappings/` directory is mounted by `deploy/compose` and by the Testcontainers ITs,
so there is one stub with two uses.

Behaviour is selected by **account-number prefix** (`ACC-OK-*`, `ACC-NSF-*`, `ACC-SLOW-*`, …). The
full table is in [docs/testing.md](../../docs/testing.md#wallet-stub-behaviour-by-account-prefix).

Rules:
- Every behaviour documented in `api/wallet-service/**` must have a mapping here, in the same PR.
- Lower `priority` wins. Catch-alls use priority 9–10.
- Responses use WireMock response templating (`{{jsonPath request.body '$.reference'}}`, `{{now}}`).
- Stateful scenarios (e.g. `ACC-ONE-*`: first debit succeeds, then NSF) are added in M2-T5.

```bash
docker compose -f deploy/compose/docker-compose.yml up -d wallet
curl -s -XPOST localhost:8089/wallet/v1/ACC-NSF-1/debits -H 'Content-Type: application/json' \
  -d '{"reference":"p1","amount":{"minorUnits":1000,"currency":"NGN"}}'
```
