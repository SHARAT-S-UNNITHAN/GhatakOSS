# GhatakOSS
![GhatakOSS Logo](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/blob/main/images/GhatakOSSlogo.png?raw=1)

<p align="center">
  <a href="https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/latest"><img alt="Latest release" src="https://img.shields.io/badge/release-v6.5.1--ghatak.3-22c55e?style=for-the-badge&logo=android&logoColor=white"></a>
  <a href="history/README.md"><img alt="Development history" src="https://img.shields.io/badge/development%20history-daily%20log-0f766e?style=for-the-badge&logo=gitbook&logoColor=white"></a>
  <a href="CHANGELOG.md"><img alt="Changelog" src="https://img.shields.io/badge/changelog-releases-0ea5e9?style=for-the-badge&logo=markdown&logoColor=white"></a>
  <a href="LICENSE"><img alt="License GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-8b5cf6?style=for-the-badge&logo=gnu&logoColor=white"></a>
  <a href=".github/workflows/release-scheduled.yml"><img alt="Next release 1 Jan 2027 12:00 IST" src="https://img.shields.io/badge/next%20release-1%20Jan%202027%2012%3A00%20IST-f59e0b?style=for-the-badge&logo=githubactions&logoColor=white"></a>
</p>

> A free and open-source mobile pentest suite for Android, based on **StrykerOSS**.
> Authorized testing only.

GhatakOSS is a **fork of [StrykerOSS](https://github.com/zalexdev/strykerapp)** (GPL-3.0) by
[zalexdev](https://github.com/zalexdev). It keeps the complete upstream feature set — a Debian
trixie (arm64) chroot / rootless QEMU VM, Nmap, Metasploit, Nuclei, Hydra, SearchSploit, Hashcat
cracking, WiFi attacks, BLE WhisperPair, HID / DuckyScript injection, USB Arsenal, GeoMac and more —
and adds our own branding, UI changes and features on top.

- **Package / applicationId**: `com.sharat.ghatakoss`
- **Version**: 6.5.1-ghatak.3 (`versionCode 6513`), fork of upstream StrykerOSS 6.5.1 (`7590566`)
- **Next release**: 6.5.1-ghatak.4 (`versionCode 6514`) — scheduled for **1 January 2027, 12:00 IST**, built, signed and published automatically by [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml); the live release and OTA manifests stay on `6.5.1-ghatak.3` until then
- **Min SDK**: 24 (Android 7.0) · **Target SDK**: 37 · **ABI**: arm64-v8a
- **License**: [GNU GPL v3.0](LICENSE)
- **Upstream**: [github.com/zalexdev/strykerapp](https://github.com/zalexdev/strykerapp)
- **Maintainer**: Sharat S Unnithan ([@SHARAT-S-UNNITHAN](https://github.com/SHARAT-S-UNNITHAN))

> **Fork status**: full GhatakOSS rebrand done — launch/home title, packages, resources, terminal
> shell and guest tools; legacy guest-side aliases kept for the mirrored rootfs. CI build
> passing, runtime assets mirrored into our own releases. Works on **rooted and non-rooted**
> arm64 devices (rootless QEMU / UML VM mode needs no root).
> What the fork changed is tracked in [`CHANGELOG.md`](CHANGELOG.md),
> [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md) and the dated
> **[`history/`](history/README.md) daily log**; the roadmap and feature backlog live in
> [`docs/FORK_PLAN.md`](docs/FORK_PLAN.md) and [`docs/FEATURE_IDEAS.md`](docs/FEATURE_IDEAS.md).

---

## 📜 Development history

<p>
  <a href="history/README.md"><img alt="Open daily log" src="https://img.shields.io/badge/OPEN%20DAILY%20LOG%20%E2%86%92-history%2F-0f766e?style=for-the-badge&logo=gitbook&logoColor=white"></a>
</p>

Every feature I implement and every change I make to the fork is logged with **date, time (IST)
and commit** in the **[`history/`](history/README.md)** folder — one markdown file per day,
plus a release timeline and an at-a-glance dashboard.

| Date (IST) | Milestone | What was implemented / changed | Daily log |
| --- | --- | --- | --- |
| **26 Dec 2026** · 22:49 | **`v6.5.1-ghatak.3`** | **Automatic updates** — 15-minute background checks + check on launch, automatic APK download with SHA-256 verification, **silent install with root** (`su` + `pm install -r`), automatic system-installer fallback on non-root/rootless, "Update ready to install" notification, **Settings → System → Automatic updates** toggle (EN + ZH) | [`2026-12-26.md`](history/2026-12-26.md) |
| **26 Dec 2026** · evening | **UI concepts + Concept G Soft UI** | All 10 Material 3 concepts archived in **`ui-designs/`**; **Concept G · Soft UI / Claymorphism** implemented with **24 colour-palette themes** (`Settings → Appearance & Soft UI themes`), new **Neon GhatakOSS Cyber Emblem** icon/logo, **creator credits for Sharat S Unnithan** (GitHub, LinkedIn, YouTube, Instagram); `6.5.1-ghatak.4` scheduled for **1 Jan 2027, 12:00 IST** | [`2026-12-26.md`](history/2026-12-26.md) |
| **26 Dec 2026** · 20:37 | **`v6.5.1-ghatak.2`** | **Full GhatakOSS rebrand release** — every Stryker label replaced in UI/code/resources/guest tools, host paths migrated to `/data/local/ghatakoss` + `/sdcard/GhatakOSS`, new guest-core bundle, OTA manifest → `ghatak_manifest.json` with legacy sync | [`2026-12-26.md`](history/2026-12-26.md) |
| **24 Dec 2026** · 00:08 | **Rename commit** | Full rename code change (`cf5880d`) + logo added to repo and README | [`2026-12-24.md`](history/2026-12-24.md) |
| **23 Dec 2026** · 22:36 | **`v6.5.1-ghatak.1`** | **Fork launch** — own package `com.sharat.ghatakoss`, own CI APK artifacts, own release channel + OTA manifest, GhatakOSS icon/logo artwork, About upstream credit, docs | [`2026-12-23.md`](history/2026-12-23.md) |

*Newest first · maintained with every change — see [`history/TEMPLATE.md`](history/TEMPLATE.md).*

---

## Soft UI themes, Neon emblem & scheduled release

<!-- SCHEDULED_RELEASE_START -->
> **Scheduled:** `v6.5.1-ghatak.4` is set to be built, signed and published automatically on
> **1 January 2027, 12:00 IST** by
> [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml)
> (`cron: '30 6 1 1 *'` UTC = 12:00 IST, with an IST date guard). Until then, the live release
> and both OTA manifests stay on [`v6.5.1-ghatak.3`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.3).

> **Pre-flight verified:** a manual dry-run (`workflow_dispatch`) on 26 Dec 2026 built, signed and
> signature-verified the `6.5.1-ghatak.4` release APK successfully (run `51989606071`) without
> publishing; OTA manifests were not changed.
<!-- SCHEDULED_RELEASE_END -->

**Concept G · Soft UI / Claymorphism** is the selected Material 3 direction, now built into the app:

- **`Settings → Appearance & Soft UI themes`** offers **24 colour palettes**, each with its own
  light and dark Material 3 tonal roles (Mint Clay default, Peach Clay, Lavender Cloud, Sky Putty,
  Rose Quartz, Butter Cream, Sage Garden, Coral Reef, Ocean Foam, Lilac Mist, Apricot Sand,
  Matcha Latte, Blueberry Milk, Strawberry Mochi, Pistachio, Cotton Candy, Terracotta, Glacier,
  Honeycomb, Orchid, Sea Salt, Ember, Graphite, Midnight Neon). Tap a clay card to apply it;
  every palette follows the device light/dark mode and recolours surfaces, accents, switches,
  dialogs, sheets and system bars.
- Puffy clay cards (24–28dp radii, soft tonal containers), pill quick actions and a floating
  navigation bar restyle the dashboard, settings, About and other key screens.
- The new **Neon GhatakOSS Cyber Emblem** is the app icon (adaptive, round, legacy), Play icon,
  About hero, Welcome slide, drawer header and toolbar brand mark.
- **Created by Sharat S Unnithan** — [GitHub](https://github.com/SHARAT-S-UNNITHAN) ·
  [LinkedIn](https://www.linkedin.com/in/sharat-s-unnithan-b363852a7) ·
  [YouTube](https://www.youtube.com/@gamersharat) ·
  [Instagram](https://www.instagram.com/gamer_sharat_/). The About screen now links all four.
- **All 10 reviewed Material 3 UI concepts (A–J)** are archived in [`ui-designs/`](ui-designs/README.md)
  with a browser gallery ([`ui-designs/index.html`](ui-designs/index.html)), per-concept HTML,
  full-resolution light + dark PNGs and a README.
- GhatakOSS remains a GPL-3.0 fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) by
  [zalexdev](https://github.com/zalexdev); upstream attribution and history are preserved.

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

- **Any arm64 Android 7.0+ device works without root** via the rootless QEMU / UML VM engine
  (the VM and its Debian image are downloaded inside the app).
- **Root (optional, Magisk or KernelSU recommended)** enables the native chroot engine and
  hardware-level modules (e.g. USB gadget / HID Arsenal, monitor-mode Wi-Fi on some setups).
- **~1 GB free internal storage** for the chroot / VM image, bundled tools and signatures.
- **External monitor-mode USB Wi-Fi adapter** for handshake capture and deauthentication
  (Atheros AR9271 / Realtek 88XXAU recommended).
- **Gadget-capable kernel (optional, root)** for HID Attacks and USB Arsenal.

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
GHATAK_RELEASE_STORE_FILE=/path/to/keystore.jks
GHATAK_RELEASE_STORE_PASSWORD=...
GHATAK_RELEASE_KEY_ALIAS=...
GHATAK_RELEASE_KEY_PASSWORD=...
```

If unset, the release build is left unsigned. (The earlier `STRYKER_RELEASE_*` names are no
longer read.)

---

## Installation (end users)

1. Install the APK on a rooted device (`adb install GhatakOSS.apk` or sideload).
2. On first launch the in-app installer requests root, runtime permissions, downloads the Debian
   trixie arm64 chroot and mounts it at `/data/local/ghatakoss/release` (existing installs at
   `/data/local/stryker` are migrated automatically).
3. Open the built-in terminal (drawer → **Terminal**) for a shell straight into the chroot.
4. Plug in a supported USB Wi-Fi adapter for monitor-mode features.

> Runtime share folders use `/sdcard/GhatakOSS` (migrated from `/sdcard/Stryker`). Inside the
> mirrored upstream rootfs/chroot, legacy guest-side names (`/sdcard/Stryker` mountpoint,
> `strykershare` 9p tag, `/stryker-init`, `/usr/local/lib/stryker/systemctl`,
> `/etc/stryker_profile.sh`) remain as compatibility aliases until those large assets are
> rebuilt from source. The app exposes `/sdcard/GhatakOSS` as an alias inside the guest, so it
> works either way.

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
ui-designs/                               # All 10 Material 3 concepts (A-J) + README + gallery
scripts/publish_scheduled_release.py      # Scheduled release publisher (release + OTA manifests + docs)
.github/workflows/release-scheduled.yml   # 1 Jan 2027 12:00 IST scheduled build/sign/release
history/README.md                         # Dated daily development log + release timeline
history/YYYY-MM-DD.md                     # One file per day: time, features, changes, commits
```

### Where things are wired

- `app/build.gradle` — `namespace` / `applicationId` = `com.sharat.ghatakoss`
- `app/src/main/java/com/sharat/ghatakoss/ota/GhatakEndpoints.java` — GhatakOSS GitHub repo,
  update manifest and runtime download URLs. **Points at our own repo/releases**
  (`SHARAT-S-UNNITHAN/GhatakOSS`, release tags `chroot-650`, `rootless-650`, `rootless-main`),
  which mirror the upstream runtime assets with identical SHA-256 checksums.
- `ghatak_manifest.json` — primary OTA manifest hosted from this repo; `debian_v2`,
  `rootless_v2` and the app self-update entry point at our releases. `stryker_manifest.json`
  is kept byte-identical for clients from `6.5.1-ghatak.1` that still request the old URL.
  Legacy entries (old app versions) still reference upstream.
- `app/src/main/assets/{ghatak,ghatak_profile.sh,bootroot_env,ghatak-ch}` and
  `utils/Core.java` — hard-coded `/data/data/com.sharat.ghatakoss/files/...` paths (updated).
- `app/src/main/jni/neigh.c` — JNI symbol `Java_com_sharat_ghatakoss_...` (updated).

---

## Fork changes & contribution tracking

GhatakOSS is a fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) (GPL-3.0). The base
app and all inherited features are upstream's work.

- [`CHANGELOG.md`](CHANGELOG.md) — user-facing changes per GhatakOSS release
- [`history/README.md`](history/README.md) — **dated daily development log** with time,
  features implemented, changes and commit references
- [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md) — running log of fork contributions with
  commit hashes (who changed what, where)
- [`docs/FEATURE_IDEAS.md`](docs/FEATURE_IDEAS.md) — prioritized backlog of new features
- [`docs/FORK_PLAN.md`](docs/FORK_PLAN.md) — architecture, rebrand checklist, roadmap
- [`NOTICE.md`](NOTICE.md) — attribution and GPL-3.0 obligations
- [`ui-designs/README.md`](ui-designs/README.md) — archive of all 10 Material 3 UI concepts and the selected Concept G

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
Modifications Copyright (C) 2026 Sharat S Unnithan (SHARAT-S-UNNITHAN) and GhatakOSS contributors.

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
