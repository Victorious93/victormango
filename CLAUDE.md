# CLAUDE.md — VictorMango

Victorious Framework fleet app. Read this first, then [ARCHITECTURE.md](ARCHITECTURE.md) and [ROADMAP.md](ROADMAP.md). Next build item: ROADMAP M1.

## What it is

An Android remote for a GL.iNet 4.x travel router such as the Mango (`com.victorious.mango`, minSdk 26, compile 35). It logs in to the router's `/rpc` JSON-RPC API and shows status and starts or stops the router's WireGuard and OpenVPN clients. It runs no VPN on the phone. VictorLaunch can offer "Router VPN on / off" through the contract in `docs/specs/VPN_TOGGLE.md`.

## Build and test

```bash
./gradlew testDebugUnitTest assembleDebug
```

CI (`.github/workflows/android.yml`) runs exactly that and uploads `victormango-debug-apk`. A published release pings fleet-fdroid. `app/debug.keystore` is a public debug key; release keys are never committed.

## Where things live

`app/src/main/java/com/victorious/mango/`:
- `router/`: `GlInetAuth` (challenge, md5-crypt, login), `GlInetRpcClient`, `RouterClient`, `VpnApi`, `RouterStore` (saved login).
- `vpn/`: `VpnToggleContract`, `VpnStateCache`, `VpnStateProvider` (exported, read-only, pin-checked).
- `VpnToggleActivity`: exported entry for VPN on, off and toggle; always confirms first.
- `fleet/`: VictorLaunch signing-certificate pins. `ui/`: Compose screens and the fleet theme client.

## Rules for working here

- Nothing toggles silently. Any path that changes the router must go through the confirm dialog that names the router and profile (`docs/specs/VPN_TOGGLE.md`).
- Use only documented GL.iNet 4.x RPC calls; cite the archived API guide when adding one.
- Screens for Wi-Fi, AdGuard, tethering and firmware exist, but their router calls are stubs (`ui/screens/Screens.kt` TODOs). Don't describe them as working.
- Keep docs true to the code; label claims [Certain], [Likely] or [Guessing].
- Open draft PRs. No releases unless the owner asks.

---
Victorious Framework · written 2026-12-12 from the code at 9202387

## Standing documentation rule

Whenever you add a feature, add new code, or merge a PR that changes behavior in this repo, you MUST:

1. Update this repo's README to mirror the change, so a reader knows what the project does now.
2. Record the change for the Fleet Guide handbook (the offline fleet to-do manual maintained by the Fleet Guide bot), so the handbook stays current.

Shared fleet standard: [victorious-fleet CLAUDE.md](https://github.com/Victorious93/victorious-fleet/blob/main/CLAUDE.md) and [fleet-manifest ROADMAP.md](https://github.com/Victorious93/fleet-manifest/blob/main/ROADMAP.md).
