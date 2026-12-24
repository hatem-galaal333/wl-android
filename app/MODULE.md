# `:app`

**Purpose.** App shell: Application class (Hilt), MainActivity, bottom bar with 5 tabs, navigation graph. Holds no business logic.

**Public API.** Wires feature screens into the NavHost. Adding a tab = one entry in `TopLevelDestination` + one line in `AppNavHost`.

**May depend on.** All modules it shows (features), `:core:ui`, `:core:domain`.

**Status.** Phase 1 (shell).
