# Box Project — HK1 RBOX K8 (Android TV) tweaks

Small self-built Android apps + scripts for a rooted (KernelSU) TV box used as a
home media / gateway node. Everything here is source only; build outputs,
keystores and any credentials are excluded (see `.gitignore`).

## Components

### sleeper (`com.box.sleeper`)
An `AccessibilityService`-based idle sleeper:
- After **2 h** of no remote input it locks the screen (device-admin `lockNow()`,
  accessibility `GLOBAL_ACTION_LOCK_SCREEN` fallback) so the box stops streaming.
- **~8 s before** that sleep it first sends the launcher **HOME** intent, so a
  foreground live-TV app exits to the home screen instead of sleeping mid-video.
- Any user activity resets the idle timer.

Enabling after install:
```sh
adb shell settings put secure enabled_accessibility_services com.box.sleeper/.IdleService
adb shell settings put secure accessibility_enabled 1
adb shell dpm set-active-admin com.box.sleeper/.AdminReceiver
```

### strkeeper (`com.box.strkeeper`)
Holds a `PARTIAL_WAKE_LOCK` from boot (BOOT_COMPLETED + START_STICKY) so the box
does not enter STR deep-suspend → power-key wake is instant. No root needed for
the wakelock itself.

### scripts/
- `disable_str.bat` / `revert_str.bat` — toggle STR deep-suspend off/on via the
  kernel `wake_lock` (needs root adb). Set `BOX_IP` env first.
- `zz-keeper.sh` — KernelSU boot hook (`/data/adb/service.d/`) that re-enables
  IP forwarding and re-arms the no-suspend lock at every boot.

## Build
Requires Android build-tools (aapt2/d8/zipalign/apksigner), an `android.jar`,
and a JDK. Create your OWN keystore and pass signing info via environment
variables — do not commit it:
```powershell
keytool -genkeypair -keystore debug.keystore -alias mykey -keyalg RSA -keysize 2048 -validity 10000
$env:KS_ALIAS="mykey"; $env:KS_PASS="<your password>"
pwsh ./sleeper/build.ps1
pwsh ./strkeeper/build.ps1
```

## Notes / disclaimer
- Intended for your own device on your own network.
- No credentials, subscription URLs, keystore, or LAN IPs are included.
