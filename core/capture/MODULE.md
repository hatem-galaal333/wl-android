# `:core:capture`

**Purpose.** Reading SMS and notifications, first import of the last 90 days, dedup, hand-off to parsers.

**Public API.** `SmsReceiver` and `FinancialNotificationListener` (declared in this module's manifest), `SampleRecorder`, and the DataStore implementation of `CaptureSettings`. Never logs message text; exceptions are logged by type only.

**May depend on.** `:core:domain`, `:core:parsing`.

**Status.** Phase 2 (v0.1): live SMS receiver, notification listener (picked apps only), `SampleRecorder`, DataStore settings. Phase 3 adds the 90-day import and hand-off to parsers.
