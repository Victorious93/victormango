# Roadmap — VictorMango

Victorious Framework · 2026-12-12. One PR per item. Draft PRs only; no release without the owner's word.

| # | Item | Why | Done when |
|---|---|---|---|
| M1 | Protect the router login | Admin password sits in plain prefs and backup is on. | Password encrypted with an Android Keystore key, `RouterStore` excluded from backup (or `allowBackup="false"`), existing saved logins migrated, unit test for the store logic. |
| M2 | SHA-crypt login (alg 5 and 6) | Routers using it cannot log in. | `GlInetAuth` handles 5 and 6 with test vectors. |
| M3 | Wire the stub screens | Wi-Fi and AdGuard toggles and firmware upgrade do nothing. | Each calls the documented RPC, with confirm for changes and tests for the request shapes. |
| M4 | HTTPS with first-use pin | Credentials cross the LAN in clear text. | Optional HTTPS to the router's self-signed cert, pinned after the user confirms its fingerprint. |
| M5 | Profile import | Planned in the README. | `.conf` and QR import into the router's WireGuard client. |
| M6 | First release | None published. | Signed release from CI, only when the owner asks. |

Later: SSH fallback (ubus, uci).
