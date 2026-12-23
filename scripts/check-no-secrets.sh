#!/usr/bin/env bash
# Fails if the repository contains signing material, likely secrets, or the product display name (AC-5).
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
fail=0
if git ls-files | grep -Ei '\.(jks|keystore|p12|pem)$|(^|/)local\.properties$|(^|/)\.env$'; then
  echo "ERROR: signing material or local config is tracked." >&2; fail=1
fi
if git grep -nIE '(storePassword|keyPassword)\s*=\s*"[^"]+"' -- ':!scripts/check-no-secrets.sh'; then
  echo "ERROR: hard-coded signing password." >&2; fail=1
fi
if git grep -nIE 'AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----|AIza[0-9A-Za-z_-]{35}' -- ':!scripts/check-no-secrets.sh'; then
  echo "ERROR: something that looks like a key or token." >&2; fail=1
fi
if [ -n "${FORBIDDEN_NAME:-}" ] && git grep -nIi -- "$FORBIDDEN_NAME" >/dev/null; then
  echo "ERROR: the display name appears in the repository; it must be injected at build time." >&2; fail=1
fi
[ "$fail" -eq 0 ] && echo "No secrets found."
exit "$fail"
