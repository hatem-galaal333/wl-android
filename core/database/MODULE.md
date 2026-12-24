# `:core:database`

**Purpose.** Room + SQLCipher database, DAOs, migrations, repository implementations.

**Public API.** Repository implementations of the interfaces in `:core:domain`.

**May depend on.** `:core:domain`.

**Status.** Phase 2 (v0.1): encrypted `ledger.db` (SQLCipher, ADR-012) with `sample` and `capture_counter` tables, `RoomSampleRepository`. Schema exported to `schemas/`.
