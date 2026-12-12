# Architecture — VictorMango

Victorious Framework · written 2026-12-12 from the code at 9202387. Labels: [Certain] read in the code, [Likely] strong inference, [Guessing] assumption.

## 1. Shape

[Certain] One module, `:app`: 20 Kotlin sources and 5 unit-test files (auth vectors, VPN API, toggle contract, fleet theme contract and read-only checks).

```
UI (Compose) ──▶ RouterClient ──▶ GlInetRpcClient ──HTTP──▶ http://<router>/rpc
                     │                  challenge → md5-crypt → login → call [sid, module, fn, params]
                     └─ VpnApi: wg-client / ovpn-client get_status, start, stop
VpnToggleActivity (exported) ──confirm dialog──▶ VpnApi
VpnStateProvider (exported, READ_VPN_STATE + VictorLaunch pin) ◀── VictorLaunch tiles
```

## 2. Surfaces

[Certain] from `app/src/main/AndroidManifest.xml`:
- `MainActivity`: launcher, with static shortcuts `vpn_on` and `vpn_off`.
- `VpnToggleActivity`: exported with no permission, actions `VPN_ON`, `VPN_OFF`, `VPN_TOGGLE`. Any app can open it, but it only shows the confirm dialog; the user must tap.
- `vpn.VpnStateProvider`: exported, needs `com.victorious.mango.permission.READ_VPN_STATE` (declared here) and passes `VictorLaunchPins.isTrusted` on the caller's package and certificate.
- `FleetThemeChangedReceiver`: exported; only refreshes the fleet theme.
- Permissions: `INTERNET`, `ACCESS_NETWORK_STATE`. Cleartext traffic is on because the router is reached over plain HTTP on the LAN.

## 3. Data

[Certain] `RouterStore` keeps host, username and password in plain `SharedPreferences` (`MODE_PRIVATE`). The manifest does not set `android:allowBackup`, so it defaults to true.

## 4. Known gaps

1. **[Certain] Router admin password stored unencrypted, and [Likely] included in device backups** because backup is not turned off.
2. **[Certain] Only md5-crypt login works**; SHA-crypt (`alg` 5 and 6) throws, so routers set to those cannot log in.
3. **[Certain] Wi-Fi, AdGuard Home, tethering and firmware upgrade are UI stubs.**
4. **[Certain] No profile import (`.conf`, QR) and no SSH fallback.**
5. **[Certain] Credentials go over plain HTTP** on the LAN; GL.iNet 4.x also serves HTTPS with a self-signed certificate. [Guessing] pinning that certificate on first use would close this.
6. **[Certain] No release published.**
