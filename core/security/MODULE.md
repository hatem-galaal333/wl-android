# `:core:security`

**Purpose.** App lock, biometric prompt, Keystore helpers, database key management.

**Public API.** Lock and key APIs.

**May depend on.** Nothing yet.

**Status.** Phase 2: `DatabaseKeyProvider` (random 256-bit key, wrapped by an AndroidKeyStore AES-GCM key, stored in no-backup storage). App lock: Phase 7.
