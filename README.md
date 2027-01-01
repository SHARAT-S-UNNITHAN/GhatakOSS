# GhatakOSS
![GhatakOSS Logo](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/blob/main/images/GhatakOSSlogo.png?raw=1)

<p align="center">
  <a href="https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/latest"><img alt="Latest release" src="https://img.shields.io/badge/release-6--5--1-ghatak--6-22c55e?style=for-the-badge&logo=android&logoColor=white"></a>
  <a href="history/README.md"><img alt="Development history" src="https://img.shields.io/badge/development%20history-daily%20log-0f766e?style=for-the-badge&logo=gitbook&logoColor=white"></a>
  <a href="CHANGELOG.md"><img alt="Changelog" src="https://img.shields.io/badge/changelog-releases-0ea5e9?style=for-the-badge&logo=markdown&logoColor=white"></a>
  <a href="LICENSE"><img alt="License GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-8b5cf6?style=for-the-badge&logo=gnu&logoColor=white"></a>
  <a href="docs/release-notes-6.5.1-ghatak.6.md"><img alt="Release notes" src="https://img.shields.io/badge/release%20notes-6--5--1-ghatak--6-0ea5e9?style=for-the-badge&logo=readme&logoColor=white"></a>
</p>

> A free and open-source mobile pentest suite for Android, based on **StrykerOSS**.
> Authorized testing only.

GhatakOSS is a **fork of [StrykerOSS](https://github.com/zalexdev/strykerapp)** (GPL-3.0) by
[zalexdev](https://github.com/zalexdev). It keeps the complete upstream feature set — a Debian
trixie (arm64) chroot / rootless QEMU VM, Nmap, Metasploit, Nuclei, Hydra, SearchSploit, Hashcat
cracking, WiFi attacks, BLE WhisperPair, HID / DuckyScript injection, USB Arsenal, GeoMac and more —
and adds our own branding, UI changes and features on top: **Soft UI clay themes, the Neon
GhatakOSS Cyber Emblem and the new Toolbox (Phase 1 web app testing: sqlmap, ffuf, Nikto, WhatWeb,
WPScan)**.

- **Package / applicationId**: `com.sharat.ghatakoss`
- **Version**: 6.5.1-ghatak.6 (`versionCode 6516`), fork of upstream StrykerOSS 6.5.1 (`7590566`)
- **Latest release**: 6.5.1-ghatak.6 (`versionCode 6516`) — Clear update data button, released **1 January 2027, 21:27 IST** via a `workflow_dispatch` run of [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) (`dry_run=false`, run `53161781232`) — ahead of the scheduled target of 15 January 2027, 12:00 IST — so the signed APK could be delivered immediately; the 15 Jan retry ticks stay armed and skip as already-published no-ops; OTA manifests now point at this release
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
| **1 Jan 2027** · 21:27 | **`v6.5.1-ghatak.6`** | **Clear update data** button in Settings → System → Automatic updates — clears downloaded update APK/partial file, pending flags, cached manifest and update notifications, then re-checks immediately when auto-update is on; built, signed and published via `workflow_dispatch` (`dry_run=false`, run `53161781232`) | [`2027-01-01.md`](history/2027-01-01.md) |
| **1 Jan 2027** · 20:54 | **`v6.5.1-ghatak.5`** | **Toolbox — Phase 1: web app testing** — new drawer hub + five on-demand Kali tools (sqlmap, ffuf, Nikto, WhatWeb, WPScan), inline help, live output, parsed findings, report export; 7 UI mockups in `docs/screenshots/`; built, signed and published via `workflow_dispatch` (`dry_run=false`, run `53157943482`) ahead of the 15 Jan 2027 scheduled target — the 15 Jan retry ticks now skip as already-published no-ops | [`2027-01-01.md`](history/2027-01-01.md) |
| **1 Jan 2027** · 12:00 | **`v6.5.1-ghatak.4`** | **Concept G · Soft UI** with 24 palette themes, Neon GhatakOSS Cyber Emblem, creator credits, `ui-designs/` archive — released via manual `workflow_dispatch` (run `53152668800`) after GitHub dropped the `30 6 1 1 *` cron trigger | [`2027-01-01.md`](history/2027-01-01.md) |
| **26 Dec 2026** · 22:49 | **`v6.5.1-ghatak.3`** | **Automatic updates** — 15-minute background checks + check on launch, automatic APK download with SHA-256 verification, **silent install with root** (`su` + `pm install -r`), automatic system-installer fallback on non-root/rootless, "Update ready to install" notification, **Settings → System → Automatic updates** toggle (EN + ZH) | [`2026-12-26.md`](history/2026-12-26.md) |
| **26 Dec 2026** · evening | **UI concepts + Concept G Soft UI** | All 10 Material 3 concepts archived in **`ui-designs/`**; **Concept G · Soft UI / Claymorphism** implemented with **24 colour-palette themes** (`Settings → Appearance & Soft UI themes`), new **Neon GhatakOSS Cyber Emblem** icon/logo, **creator credits for Sharat S Unnithan** (GitHub, LinkedIn, YouTube, Instagram); `6.5.1-ghatak.4` scheduled for **1 Jan 2027, 12:00 IST** | [`2026-12-26.md`](history/2026-12-26.md) |
| **26 Dec 2026** · 20:37 | **`v6.5.1-ghatak.2`** | **Full GhatakOSS rebrand release** — every Stryker label replaced in UI/code/resources/guest tools, host paths migrated to `/data/local/ghatakoss` + `/sdcard/GhatakOSS`, new guest-core bundle, OTA manifest → `ghatak_manifest.json` with legacy sync | [`2026-12-26.md`](history/2026-12-26.md) |
| **24 Dec 2026** · 00:08 | **Rename commit** | Full rename code change (`cf5880d`) + logo added to repo and README | [`2026-12-24.md`](history/2026-12-24.md) |
| **23 Dec 2026** · 22:36 | **`v6.5.1-ghatak.1`** | **Fork launch** — own package `com.sharat.ghatakoss`, own CI APK artifacts, own release channel + OTA manifest, GhatakOSS icon/logo artwork, About upstream credit, docs | [`2026-12-23.md`](history/2026-12-23.md) |

*Newest first · maintained with every change — see [`history/TEMPLATE.md`](history/TEMPLATE.md).*

---

## Toolbox — Phase 1: web app testing (sqlmap, ffuf, Nikto, WhatWeb, WPScan)

![Toolbox hub (UI mockup)](docs/screenshots/01_toolbox_hub.png)

**Toolbox** is a new drawer entry that brings Kali-style web application testing tools to
GhatakOSS. Tools are installed **on demand inside the Debian chroot / rootless VM** — nothing is
bundled in the APK, no root or USB adapter is needed, and the APK size is unchanged.

| Tool | What it does | Install source |
| --- | --- | --- |
| **SQL Injection** (`sqlmap`) | Detects and exploits SQL injection in GET/POST/cookie parameters; batch mode, level 1–5, risk 1–3, random User-Agent, confirmed parameter findings. | Debian apt |
| **Content Discovery** (`ffuf`) | Directory, file, extension and vhost fuzzing around `FUZZ`; picks wordlists from GhatakOSS **Wordlists**; every hit listed with its HTTP status. | Debian apt with automatic GitHub arm64 release fallback |
| **Web Server Scan** (`nikto`) | Dangerous files, misconfigurations, outdated software and tuning codes; optional forced TLS. | Debian apt |
| **Tech Fingerprint** (`whatweb`) | CMS, frameworks, servers and versions with selectable aggression level. | Debian apt |
| **WordPress Scan** (`wpscan`) | Enumerates WordPress versions, plugins, themes and users; optional WPScan API token for vulnerability data. | RubyGems (Ruby toolchain installed on demand) |

Every tool screen has:

- **Install once** — card shows whether the binary exists in the guest; the live install log streams
  apt / GitHub / gem output and turns green when ready.
- **Guided form** — typed fields, dropdowns and switches with defaults, inline hints, required-field
  validation and remembered inputs.
- **Live output** — the exact command and all output stream in real time with auto-scroll; **Stop**
  kills the run cleanly.
- **Parsed findings** — results are extracted and colour-coded by severity (sqlmap injectable
  parameters/DBMS, ffuf hits + status codes, Nikto findings, WhatWeb technology lines, WPScan
  `[+]` / `[!]` findings) with a running count.
- **Export / share report** — one tap creates a timestamped text report (findings + full transcript)
  and shares it through any app.
- **Inline advanced help** — what the tool does and how to use it, right on the screen.

### Screenshots (UI mockups)

These images are **design mockups of the new screens**, not device captures (GhatakOSS is built in
CI with no phone attached). Full gallery: [`docs/screenshots/`](docs/screenshots/README.md).

| SQL Injection (sqlmap) | Content Discovery (ffuf) | Web Server Scan (Nikto) |
| --- | --- | --- |
| ![SQL Injection](docs/screenshots/02_sql_injection.png) | ![Content Discovery](docs/screenshots/03_content_discovery.png) | ![Web Server Scan](docs/screenshots/04_web_server_scan.png) |

| Tech Fingerprint (WhatWeb) | WordPress Scan (WPScan) | First-time ffuf install |
| --- | --- | --- |
| ![Tech Fingerprint](docs/screenshots/05_tech_fingerprint.png) | ![WordPress Scan](docs/screenshots/06_wordpress_scan.png) | ![ffuf installation](docs/screenshots/07_ffuf_installation.png) |

> **Authorised testing only.** These tools send real traffic to the targets you enter — only scan
> systems you own or have explicit written permission to test.

![Phase 1 released](https://img.shields.io/badge/Phase%201-released%201%20Jan%202027-22c55e?style=for-the-badge&logo=githubactions&logoColor=white)

<!-- SCHEDULED_RELEASE_65_START -->
> **Released:** `v6.5.1-ghatak.5` (**Toolbox — Phase 1: web app testing**) was built, signed and published on **1 January 2027, 20:54 IST** via a `workflow_dispatch` run of [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) — ahead of its scheduled target of 15 January 2027, 12:00 IST — so the signed APK could be delivered immediately; the 15 Jan retry ticks stay armed and skip as already-published no-ops. OTA manifests now point at this release. SHA-256: `60e4fea42fb73c890b28b98de5d9165c523a5be63327e4a5398f0c0445124dec`.
<!-- SCHEDULED_RELEASE_65_END -->

<!-- SCHEDULED_RELEASE_66_START -->
> **Released:** `v6.5.1-ghatak.6` (**Clear update data button**) was built, signed and published on **1 January 2027, 21:27 IST** via a `workflow_dispatch` run of [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml) (`dry_run=false`, run `53161781232`) — ahead of the scheduled target of 15 January 2027, 12:00 IST — so the signed APK could be delivered immediately; the 15 Jan retry ticks stay armed and skip as already-published no-ops. Release notes: [`docs/release-notes-6.5.1-ghatak.6.md`](docs/release-notes-6.5.1-ghatak.6.md). SHA-256: `4a3e5614c9dabab04fdc438562854cb2509b3c014371477ed24567ac17917d51`.
<!-- SCHEDULED_RELEASE_66_END -->

---

## Soft UI themes, Neon emblem & scheduled release

<!-- SCHEDULED_RELEASE_START -->
> **Released:** `v6.5.1-ghatak.4` was built, signed and published on **1 January 2027** (scheduled 12:00 IST) by [`.github/workflows/release-scheduled.yml`](.github/workflows/release-scheduled.yml). GitHub's scheduler silently dropped the `30 6 1 1 *` cron trigger, so the scheduled workflow was started manually with `workflow_dispatch` (run `53152668800` on `e9d3069`) after two publisher bugs were fixed (`7c4674d`, `e9d3069`). OTA manifests point at this release. SHA-256: `7f6191bc8d9cea6b65c913cedf4bb082a3431064f35721b82204ccb0f8d4360b`.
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

> **Package conflict when installing?** Android shows *"package conflicts with an existing
> package"* when an app with the same package (`com.sharat.ghatakoss`) is already installed but
> signed with a different key (for example an older sideloaded or debug build). Back up what you
> need, uninstall the existing GhatakOSS, then install the release APK. Also check dual apps,
> work profile or a second user. Release APKs from this repo (`.4`, `.5`, `.6`, …) share the same
> release key, so installing one over another is a normal in-place update.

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
app/src/main/java/com/sharat/ghatakoss/toolbox/  # Phase 1 Toolbox (catalog, engine, installer, UI)
docs/screenshots/                         # Toolbox UI mockups + gallery README
scripts/publish_scheduled_release.py      # Scheduled release publisher (release + OTA manifests + docs)
.github/workflows/release-scheduled.yml   # Release workflow (15 Jan 2027 12:00 IST schedule + retry ticks; v6.5.1-ghatak.6 already published 1 Jan 2027, so ticks no-op)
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
