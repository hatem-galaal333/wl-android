# `:feature:samples`

**Purpose.** Sample collector screen (G5-4, v0.1): on/off switch, counters (saved, SMS, notifications, blocked sensitive), latest masked samples, export, delete all.

**Public API.** `samplesScreen(onBack, onOpenPermissions, onOpenApps)` nav-graph builder and `SAMPLES_ROUTE`.

**May depend on.** `:core:domain`, `:core:ui`. **Never another `:feature:*`** (enforced by `verifyModuleRules`).

**Export.** JSON Lines (ADR-013) written to `cache/exports/` (one file at a time) and shared through the system share sheet via a non-exported `FileProvider` limited to that folder.

**Help (؟).** In this module's strings (`samples_help_*`).

**Status.** Phase 2. Can be removed after the parsers are built without touching other features.
