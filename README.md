# GhatakOSS

> A free and open-source mobile pentest suite for Android, based on **StrykerOSS**.
> Authorized testing only.

GhatakOSS is a **fork of [StrykerOSS](https://github.com/zalexdev/strykerapp)** (GPL-3.0) by
[zalexdev](https://github.com/zalexdev). It keeps the complete upstream feature set — a Debian
trixie (arm64) chroot / rootless QEMU VM, Nmap, Metasploit, Nuclei, Hydra, SearchSploit, Hashcat
cracking, WiFi attacks, BLE WhisperPair, HID / DuckyScript injection, USB Arsenal, GeoMac and more —
and adds our own branding, UI changes and features on top.

- **Package / applicationId**: `com.sharat.ghatakoss`
- **Version**: 6.5.1 (fork of upstream `7590566`, upstream version 6.5.1)
- **Min SDK**: 24 (Android 7.0) · **Target SDK**: 37 · **ABI**: arm64-v8a
- **License**: [GNU GPL v3.0](LICENSE)
- **Upstream**: [github.com/zalexdev/strykerapp](https://github.com/zalexdev/strykerapp)

> ⚠️ **Fork status**: the rebrand scaffold is in place (package, app name, attribution, plan).
> UI restyling and new features are tracked in [`docs/FORK_PLAN.md`](docs/FORK_PLAN.md).

---

## Capabilities (inherited from StrykerOSS)

| Module | Description |
| --- | --- |
| **Dashboard** | Live overview of the chroot, USB adapters, mounted state and quick actions. |
| **WiFi networks** | Scan, deauth, handshake capture, WPS attacks (Pixie Dust, common pins, custom pins) via external monitor-mode adapters. |
| **Handshakes** | Local handshake storage with rename, share, export to OnlineHashCrack and on-device cracking via Hashcat. |
| **MAC changer** | Inline + dedicated MAC randomizer with persistent profiles. |
| **WhisperPair (BLE)** | Fast Pair device discovery, CVE-2025-36911 vulnerability check and exploit chain, post-pair account-key write and HFP audio capture/passthrough. |
| **Local network** | Nmap host discovery, port scans, OS fingerprinting, per-device exploit dispatch with a live terminal. |
| **Nmap** | Direct Nmap interface with custom scripts, NSE, and exported reports. |
| **Web scanner (Nuclei)** | Multi-target Nuclei scans with severity-grouped findings and per-finding evidence. |
| **Arsenal** | Custom exploit / scanner database with template arguments (`{IP}`, `{PORT}`, `{MAC}`, `{GW}`, `{MASK}`). |
| **HID Attacks** | DuckyScript-compatible USB HID injection, 7 keyboard layouts, live execution log and sample payloads. |
| **USB Arsenal** | USB-gadget profile manager — HID keyboard/mouse, mass storage, RNDIS/ECM/ACM functions, custom VID/PID, `.img`/`.iso` mounting. |
| **Metasploit** | Native MSF console inside the chroot with sessions, payload generation and module browser. |
| **GeoMac** | OSM-based map of captured BSSIDs / handshakes with KML/CSV export. |
| **VNC desktop** | In-chroot XFCE/Xfce-VNC session viewed locally. |
| **Core manager** | Mount / unmount / repair the chroot and manage installed components. |

See the upstream [README](https://github.com/zalexdev/strykerapp#readme) and
[THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) for full details.

---

## Requirements

- **Rooted Android device** (Magisk or KernelSU recommended) — or the rootless QEMU mode.
- **~1 GB free internal storage** for the chroot, bundled tools and signatures.
- **External monitor-mode USB Wi-Fi adapter** for handshake capture and deauthentication
  (Atheros AR9271 / Realtek 88XXAU recommended).
- **Gadget-capable kernel (optional)** for HID Attacks and USB Arsenal.

---

## Build

Standard Android Gradle build (JDK 17, Android SDK 37, NDK 25.1.8937393, arm64-v8a).

```bash
./gradlew assembleDebug      # Debug APK
./gradlew assembleRelease    # Release APK (minified + R8)
./gradlew installDebug       # Install on a connected device
```

Output APKs land in `app/build/outputs/apk/`. CI builds on every push via
[`.github/workflows/android.yml`](.github/workflows/android.yml).

### Release signing

Set these in `~/.gradle/gradle.properties` or the environment:

```
STRYKER_RELEASE_STORE_FILE=/path/to/keystore.jks
STRYKER_RELEASE_STORE_PASSWORD=...
STRYKER_RELEASE_KEY_ALIAS=...
STRYKER_RELEASE_KEY_PASSWORD=...
```

The `STRYKER_RELEASE_*` property names are kept from upstream for compatibility. If unset, the
release build is left unsigned.

---

## Installation (end users)

1. Install the APK on a rooted device (`adb install GhatakOSS.apk` or sideload).
2. On first launch the in-app installer requests root, runtime permissions, downloads the Debian
   trixie arm64 chroot and mounts it at `/data/local/stryker/release`.
3. Open the built-in terminal (drawer → **Terminal**) for a shell straight into the chroot.
4. Plug in a supported USB Wi-Fi adapter for monitor-mode features.

> Runtime storage paths (`/data/local/stryker`, `/sdcard/Stryker`) intentionally keep their
> upstream names so the upstream chroot rootfs and scripts stay compatible. They will be renamed
> only after we mirror the rootfs ourselves — see the fork plan.

---

## Project layout

```
app/
├── src/main/java/com/sharat/ghatakoss/   # Single-Activity host, feature modules
│   ├── MainActivity.java                 # Drawer navigation host
│   ├── about/ appintro/ arsenal/ coremanger/ custom/
│   ├── dashboard/ geomac/ handshakes/ hid/ hydra/
│   ├── localnetwork/ macchanger/ metasploit/ nmap/ nuclei/
│   ├── ota/ install/ engine/ searchsploit/ settings/
│   ├── usbarsenal/ utils/ vnc/ wifi/ wpair/ ...
├── src/main/jni/                         # Native code (ndk-build)
├── src/main/assets/                      # Chroot scripts, wordlists, busybox
└── src/main/res/                         # Layouts, drawables, strings, themes
terminal/  chrome-tabs/  NeoLang/  Xorg/  NeoTermBridge/   # Gradle subprojects
docs/FORK_PLAN.md                         # Fork roadmap and rebrand checklist
```

### Where things are wired

- `app/build.gradle` — `namespace` / `applicationId` = `com.sharat.ghatakoss`
- `app/src/main/java/com/sharat/ghatakoss/ota/StrykerEndpoints.java` — upstream GitHub repo,
  update manifest and chroot download URLs. **Still points at upstream** until we mirror assets
  into our own releases.
- `app/src/main/assets/{stryker,stryker-ch,bootroot_env,android-su}` and
  `utils/Core.java` — hard-coded `/data/data/com.sharat.ghatakoss/files/...` paths (updated).
- `app/src/main/jni/neigh.c` — JNI symbol `Java_com_sharat_ghatakoss_...` (updated).

---

## Contributing to the fork

- Keep modules self-contained under `com.sharat.ghatakoss.<module>`.
- Reuse `Core.java` helpers (SharedPreferences, SQLite, asset extraction, root process
  execution) instead of re-rolling them.
- Funnel root commands through `Core.generateSuProcess()`.
- Match the existing Material 3 design language.
- Never drop upstream attribution or the GPL-3.0 license.

---

## License

GhatakOSS is free software: you can redistribute it and/or modify it under the terms of the
**GNU General Public License v3.0** as published by the Free Software Foundation. The full text
is in [`LICENSE`](LICENSE).

```
GhatakOSS — a mobile pentest suite for Android.
Based on StrykerOSS, Copyright (C) 2021-2026 zalexdev.
Modifications Copyright (C) 2026 GhatakOSS contributors.

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.
```

Bundled third-party components keep their own GPLv3-compatible licenses — see
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md) and the in-app *About → Open-source licenses*
screen. See [`NOTICE.md`](NOTICE.md) for fork attribution.

## Disclaimer

GhatakOSS is provided **for authorized security testing, education and research only**. You are
responsible for complying with all applicable laws and obtaining explicit permission before
testing any system or device you do not own. The authors accept no liability for misuse.
