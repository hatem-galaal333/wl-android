# Project map

Read this first. It says which module owns which screen, rule or table, so a change touches one place.

## Rules (ADR-010)
- A `:feature:*` module never depends on another `:feature:*`. Screens talk through navigation routes in `:app`.
- `:core:domain` depends on nothing; `:core:parsing` only on `:core:domain`. Both are pure Kotlin.
- `:core:*` never depends on `:feature:*` or `:app`.
- `./gradlew check` runs `verifyModuleRules` in every module and fails the build if a rule is broken.

## Where to change what
| I want to change… | Go to |
|---|---|
| Colours, fonts, dark mode | `core/ui/.../theme/` |
| The top bar or the ؟ help sheet for every screen | `core/ui/.../components/AppTopBar.kt`, `HelpSheet.kt` |
| The help text of one screen | that feature's `res/values*/strings.xml` (`*_help_*`) |
| Bottom-bar tabs | `app/.../navigation/TopLevelDestination.kt` + `AppShell.kt` |
| Money arithmetic or rounding | `core/domain/.../money/Money.kt` (+ `MoneyTest`) |
| Version number | `gradle.properties` → `wl.versionName` |
| Library versions | `gradle/libs.versions.toml` |
| Shared build settings (SDK, lint, Kotlin) | `build-logic/convention/` |
| CI / release | `.github/workflows/` |
| Which messages are kept, dropped or masked (collector) | `core/parsing/.../sample/` + golden file `core/parsing/src/test/resources/golden/samples.txt` |
| The database key or encryption | `core/security/.../KeystoreDatabaseKeyProvider.kt`, `core/database/.../DatabaseModule.kt` (ADR-012) |
| SMS / notification capture | `core/capture/` (receiver, listener, `SampleRecorder`) |
| Export file format | `core/domain/.../sample/SampleJson.kt` (ADR-013) |

## Core modules
| Module | Owns |
|---|---|
| `:app` | App shell: Application class (Hilt), MainActivity, bottom bar with 5 tabs, navigation graph. Holds no business logic. |
| `:core:domain` | Pure Kotlin business model and rules: `Money` (integer minor units, ADR-003), `CurrencyCode`, `Clock`. No Android, no database. |
| `:core:parsing` | Turns an SMS/notification text into a parsed transaction. One parser per sender; pure Kotlin so every rule has golden tests. |
| `:core:database` | Room + SQLCipher database, DAOs, migrations, repository implementations. |
| `:core:capture` | Reading SMS and notifications, first import of the last 90 days, dedup, hand-off to parsers. |
| `:core:reports` | Report calculations and Excel/PDF file generation. |
| `:core:email` | Manual send (intent to the mail app) and automatic SMTP send with Gmail App Password stored via Keystore. |
| `:core:security` | App lock, biometric prompt, Keystore helpers, database key management. |
| `:core:ui` | Design system: `WalletLedgerTheme` (light/dark colours from the mockups, money colours), IBM Plex Sans Arabic font, icons, `AppTopBar` with the ؟ help button, `HelpSheet`/`HelpContent`, `EmptyState`. |

## Feature modules
| Module | Owns |
|---|---|
| `:feature:onboarding` | Permissions with reasons + restricted-settings guide, app picker (Phase 2); welcome and first import later. |
| `:feature:dashboard` | Home tab: wallet balances, month totals, latest transactions, review alert. Phase 1: empty-state placeholder. |
| `:feature:transactions` | Transactions tab: list by day, search, filters, details, manual entry. Phase 1: placeholder. |
| `:feature:wallets` | Wallets tab: wallet list, wallet details, add/edit wallet, reconciliation. Phase 1: placeholder. |
| `:feature:tasks` | Tasks (earmarked funds inside one wallet): allocations, fees, cancel/reset cycles (FR-TSK). |
| `:feature:review` | Review queue for unsure or unparsed messages. |
| `:feature:counterparties` | People and merchants the user sends to or receives from. |
| `:feature:reports` | Reports tab: totals, trends, categories, export. Phase 1: placeholder. |
| `:feature:email` | Email report settings and sending screens (FR-EML). |
| `:feature:settings` | Settings tab: all settings grouped by topic. Phase 2: collector and permissions rows. |
| `:feature:backup` | Encrypted backup and restore. |
| `:feature:lock` | App lock screen (PIN/biometric). |
| `:feature:samples` | Sample collector (v0.1, G5-4): switch, counters, latest masked samples, export (ADR-013), delete all. |
