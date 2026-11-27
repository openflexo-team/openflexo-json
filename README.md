# openflexo-json — JSON technology adapter

**Status:** Active <!-- Active · Frozen · POC · Deprecated · Retired: same as TA-CATALOG.md -->

Reads and writes JSON documents, free or typed by a JSON schema: nodes are selected, added and removed, and the individuals of a typed document are selected.

| | |
|---|---|
| Technology | JSON, through Jackson |
| Libraries | `jackson-core` 2.22.4, `jackson-databind` 2.22.4 |
| Family | `DOC` · `R/W` (see the classification of `openflexo-technology-adapters/TA-CATALOG.md`) |
| Resource factories | `JSONSchemaResourceFactory` (.schema.json, .schemas.json), `JSONResourceFactory` (.json) |
| Test resource center | `http://www.openflexo.org/test/json` |

## FML surface

| Model slot | FML name | Roles | Edition actions and behaviours | Fetch requests |
|---|---|---|---|---|
| `JSONModelSlot` | `JSONModelSlot` | `JSONNodeRole` | `AddNode`, `DeleteNode` | `SelectNode` |
| `JSONTypedModelSlot` | `JSONTypedModelSlot` | `JSONNodeRole`, `JSONIndividualRole` | `AddNode`, `DeleteNode` | `SelectJSONIndividual`, `SelectNode`, `SelectUniqueJSONIndividual` |

## Example

VirtualModels of the test resource center, for instance `FML/TestFMLJSONVM.fml/TestFMLJSONVM.fml` (86 lines).

Scripts: `json-ta-test-rc/…/FML/AutomatedTests/`.

## Modules

| Module | Content |
|---|---|
| `json-ta` | adapter, model slots, resources, domain model, dictionaries |
| `json-ta-ui` | controller, icons, module views, inspectors |
| `json-ta-test` | tests |
| `json-ta-test-rc` | test resource center |

## Build and test

From `openflexo-dev` (local sources of the whole platform):

    ./gradlew --continue :openflexo-json:json-ta-test:cleanTest :openflexo-json:json-ta-test:test

Tests run with `ignoreFailures = true`: read the `Results:` line, not the exit status.

## Known defects and backlog

- Known defects: [KNOWN_DEFECTS.md](KNOWN_DEFECTS.md) (`JSON-D-<n>`), fixed ones in `FIXED_DEFECTS.md` (created with the first fixed defect).
- Features, evolutions and user requests: [BACKLOG.md](BACKLOG.md) (`JSON-F-<n>`).
- Issues: https://github.com/openflexo-team/openflexo-json/issues

## License

Dual-licensed under the EUPL (1.1 or later) and the GNU GPL (3 or later), as stated in the header of each source file;
[LICENSE](LICENSE) holds the text of the GPL.
