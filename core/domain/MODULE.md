# `:core:domain`

**Purpose.** Pure Kotlin business model and rules: `Money` (integer minor units, ADR-003), `CurrencyCode`, `Clock`. No Android, no database.

**Public API.** `Money`, `CurrencyCode`, `Clock`. Later: wallet/transaction/task models, balance and fee rules, repository interfaces.

**May depend on.** Nothing (rule enforced by `verifyModuleRules`).

**Status.** Phase 1: Money + tests. Phase 2: `sample` package (`Sample`, `SampleStats`, `MessageSource`, `SampleRepository`, `CaptureSettings`, `SampleJson`). Phase 3+: full model.
