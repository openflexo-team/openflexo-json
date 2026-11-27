# openflexo-json — Known defects

Defects of openflexo-json that are known and not fixed yet: symptom, what is verified, how to reproduce. Identifiers are stable and never
reused: `JSON-D-<n>`. Fixed defects go to `FIXED_DEFECTS.md`.

Status legend: `TODO` · `IN PROGRESS` · `BLOCKED` · `NOT REPRODUCED` · `DONE` · `DEFERRED`.

---

## User interface

### JSON-D-1 — The JSON adapter has no inspector of its own, and its inspector test checks the XX template  ·  `TODO`

**GitHub:** [openflexo-team/openflexo-json#2](https://github.com/openflexo-team/openflexo-json/issues/2)

**Symptom.** The four inspectors of `json-ta-ui/src/main/resources/Inspectors/JSON/` are copies of the XX template
(`XXLine`, `XXText`, `AddXXLine`, `AbstractSelectXXLine`), typed with the classes of the XX template (`org.openflexo.ta.xx…`,
renamed `org.openflexo.technologyadapter.xx…` since 2026-11-26): no JSON object, role or action has an inspector.
`TestJSONInspectors` validates `Inspectors/XX/…`, the inspectors of the XX template, so it says nothing about the JSON adapter.

**What is verified (2026-11-26, read).** The four files and the test above.

**Direction.** Remove the copies and their tests, write the inspectors of the JSON objects, roles and actions, and validate
them with a test that targets `Inspectors/JSON/`.
