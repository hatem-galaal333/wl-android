# Changelog

All notable changes. Versions follow semantic versioning.

## [0.1.0] - Unreleased (sample collector)
### Added
- Sample collector: incoming SMS and notifications from apps the user picks are checked on the device. Verification codes and card details are blocked and only counted; personal messages are ignored; phone numbers, names and reference numbers are hidden before saving.
- Encrypted database (SQLCipher) with a key protected by the Android Keystore (ADR-012).
- Screens: permissions with reasons and a guide for Android's "restricted setting", app picker with bank and wallet suggestions, sample collector (counters, latest samples, export, delete all), a status card on Home and rows in Settings.
- Export as JSON Lines through the share sheet (ADR-013). Samples older than 30 days or beyond 5,000 are removed automatically.
### Tests
- 14 golden message cases and 26 hostile cases for the rules; repository tests on an in-memory database; recorder tests; device test that the database file has no readable text.

## [0.0.1] - Unreleased
### Fixed (customer review)
- Theme sets every Material 3 colour role, so no default purple appears in the bottom bar, selected tab or help sheet.
- Help sheets on preview screens say the screen is a preview before describing future features.
- Formal Arabic in help text (no "فلتر"); bottom-bar labels stay on one line in English.
- Empty and preview screens show an icon.
- With very large system fonts the bottom bar shows only the selected label (others were cut); hidden labels are still read by TalkBack.
- `Money` rejects the single unrepresentable value (Long.MIN_VALUE) instead of printing a wrong amount.
### Added (tests)
- Harsh emulator tour on every PR (AR/EN, light/dark, largest font, small screen, rotation, process death, back button, 3000 random events, cold-start budget).
- Hostile-input money tests (100k round trips, overflow, malformed text).
### Added
- Project skeleton: `:app`, 8 core modules, 12 feature modules, convention plugins, module boundary check.
- `Money` (integer minor units) with golden tests.
- Theme (light/dark), Arabic font, bottom bar with 5 tabs, ؟ help button on every screen, placeholder screens.
- Quality gates: Android Lint, ktlint, detekt, unit tests; CI build and signed release workflow.
