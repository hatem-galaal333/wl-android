# `:feature:settings`

**Purpose.** Settings tab: all settings grouped by topic. Phase 1: placeholder.

**Public API.** `settingsScreen(onOpenSamples, onOpenPermissions)` nav-graph builder and its route constant.

**May depend on.** `:core:domain`, `:core:ui` and other `:core:*` modules it needs. **Never another `:feature:*`** (enforced by `verifyModuleRules`).

**Help (؟).** The screen's help text lives in this module's own strings (FR-HLP-3).

**Status.** Phase 2: rows for the sample collector and permissions; grows each phase.
