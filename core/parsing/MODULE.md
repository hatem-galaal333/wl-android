# `:core:parsing`

**Purpose.** Turns an SMS/notification text into a parsed transaction. One parser per sender; pure Kotlin so every rule has golden tests.

**Public API.** `MessageParser` (id, version, canHandle). Parsers arrive in Phase 3.

**May depend on.** `:core:domain` only.

**Status.** Phase 3.
