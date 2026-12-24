# `:feature:onboarding`

**Purpose.** First-run screens: welcome, permissions with reasons, first import.

**Public API.** `onboardingScreens()` with `PERMISSIONS_ROUTE` (G4-2, collector part) and `CAPTURE_APPS_ROUTE` (app picker).

**May depend on.** `:core:domain`, `:core:ui` and other `:core:*` modules it needs. **Never another `:feature:*`** (enforced by `verifyModuleRules`).

**Help (؟).** The screen's help text lives in this module's own strings (FR-HLP-3).

**Status.** Phase 2: permissions + restricted-settings guide + app picker. Welcome and first import: later phases.
