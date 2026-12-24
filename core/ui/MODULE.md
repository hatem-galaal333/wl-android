# `:core:ui`

**Purpose.** Design system: `WalletLedgerTheme` (light/dark colours from the mockups, money colours), IBM Plex Sans Arabic font, icons, `AppTopBar` with the ؟ help button, `HelpSheet`/`HelpContent`, `EmptyState`.

**Public API.** Theme and shared components. A colour, font or top-bar change is made here once.

**May depend on.** Compose only (no feature, no domain logic).

**Status.** Phase 1; Phase 2 added `AppTopBar(onBack)` and `access/CaptureAccess` (are the two collector permissions granted, re-read on resume).
