# Architecture

For the authoritative checkpoint and production status, see the [product overview](../README.md) and [version history](VERSION-HISTORY.md). Historical evidence remains pinned to its original source. This guide is an orientation layer; the linked product contracts remain authoritative.

## Canonical responsibilities

The two libraries are canonical for recorded facts. Each idea has a host-local IDEA ID; each feature has a FEAT ID and may declare originating ideas. Related ideas are explicit edges, never inferred prerequisites. Optional context dossiers are host-owned and subordinate to record identity. Assessments and capture proposals are separate host-owned inputs, not new canonical registries.

```text
Human / agent review
  -> explicit authorized record edits
     -> ideas and features (canonical)
        -> generated indexes (derived)
        -> read-only reports (derived)
Optional dossiers / assessments / proposals
  -> selected optional report inputs
```

Authority precedes changes, not the inverse. Reports, evidence references, scores and declared statuses do not authorize work. Indexes are replaceable derived views; records survive sessions in the host repository.

## Knowledge lifecycle

Discuss, capture a reviewable proposal, reconcile against existing IDs, obtain owner permission, edit canonical records, link features, retain context and inspect reports. Record implementation and testing independently of release membership. Never treat proposed capture operations as applied.

## Historical observations

Comparison examines two prepared catalogs; history examines 2–32 explicitly ordered observations of the same logical catalog. The caller establishes lineage, order and source labels; neither the helper nor recorded timestamps establishes the intervening chronology. Declared gaps remain gaps; continuity is never established automatically. Adjacent changes, decision and rationale observations, direct relationships and exact recurrence projections are derived views. No automatic Git traversal, inference of intent, evidence authentication or approval.

## Boundaries

Standalone manual operation; optional helpers; no mandatory model, service, agent harness or peer tool. No second governance system, task scheduler, generalized knowledge manager, automatic synchronization or evidence attestation. No implemented governance adapter; any future host-owned adapter requires its own decision. Read the [scope lock](../packages/provenistem/docs/PRODUCT-SCOPE-LOCK.md), [portability contract](../packages/provenistem/docs/PORTABILITY-AND-MODULE-CONTRACT.md), [isolation](../packages/provenistem/docs/ISOLATION.md) and [one-way boundary](../packages/provenistem/docs/ONE-WAY-BOUNDARY.md).
