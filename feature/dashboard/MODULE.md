# `:feature:dashboard`

**Purpose.** Home tab: wallet balances, month totals, latest transactions, review alert. Phase 1: empty-state placeholder.

**Public API.** `dashboardScreen()` nav-graph builder and its route constant.

**May depend on.** `:core:domain`, `:core:ui` and other `:core:*` modules it needs. **Never another `:feature:*`** (enforced by `verifyModuleRules`).

**Help (؟).** The screen's help text lives in this module's own strings (FR-HLP-3).

**Status.** Phase 2: collector status card. Real content Phase 4.
