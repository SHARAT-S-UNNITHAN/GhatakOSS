GhatakOSS **6.5.1-ghatak.6** — Clear update data button (automatic-update maintenance)

Based on StrykerOSS 6.5.1 by [zalexdev](https://github.com/zalexdev/strykerapp) (GPL-3.0); everything below is GhatakOSS fork-specific work by **Sharat S Unnithan**.

## What's new in 6.5.1-ghatak.6

Follow-up to Toolbox Phase 1 (`6.5.1-ghatak.5`), focused on the automatic updater.

### Clear update data button

- **Settings → System → Automatic updates** now has an outlined **Clear update data** button.
- One tap clears, on a background thread and with a confirmation toast:
  - the downloaded update APK and any partial `.part` download,
  - pending-install, permission-prompted and install-notified flags,
  - the cached OTA manifest, and
  - any update notifications.
- The **Automatic updates** toggle is kept. When it is on, a fresh update check is queued immediately after clearing, so a stuck, failed or partial update can be retried cleanly.
- New code: `AutoUpdater.clearUpdateData`, `ManifestService.clearCache`, `UpdateScheduler.cancelNow`, `clear_update_button` in `settings_main.xml`; the new strings are **English only**.

### Installation / package conflict note

- If Android reports **"package conflicts with an existing package"** while installing, the phone already has an app with package `com.sharat.ghatakoss` signed with a different key (for example an older sideloaded or debug build). Uninstall the existing GhatakOSS first (back up anything you need), then install this APK. If it still conflicts, check dual apps / work profile / a second user and uninstall it there too.
- This release is signed with the same release keystore as `6.5.1-ghatak.5`, so installing over `.5` is a normal in-place update.

## Toolbox Phase 1 (from 6.5.1-ghatak.5)

Toolbox — the drawer hub with five on-demand Kali web app testing tools (sqlmap, ffuf, Nikto, WhatWeb, WPScan) — is unchanged and still included. See [`docs/release-notes-6.5.1-ghatak.5.md`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/blob/main/docs/release-notes-6.5.1-ghatak.5.md) and the UI mockup gallery in [`docs/screenshots/`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/tree/main/docs/screenshots).

## Release & delivery

- Published **1 January 2027, 21:27 IST** via a `workflow_dispatch` run (`dry_run=false`, run `53161781232`) of `.github/workflows/release-scheduled.yml` on commit `6a1ac99675b8a47cbeefebe984446177a5595b1e`.
- The scheduled retry ticks on 15 Jan 2027 remain armed and skip as already-published no-ops because both OTA manifests report `versionCode 6516`.
- Built, signed and verified (`apksigner verify --print-certs`) by the release workflow; APK uploaded as `GhatakOSS-6.5.1-ghatak.6.apk`.

## Release facts

- Version `6.5.1-ghatak.6` (`versionCode 6516`), arm64-v8a, Android 7.0+.
- GitHub release [`v6.5.1-ghatak.6`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.6), release id `506635588`, asset id `984561314`.
- APK `GhatakOSS-6.5.1-ghatak.6.apk` — **99,498,381 bytes**, SHA-256 `4a3e5614c9dabab04fdc438562854cb2509b3c014371477ed24567ac17917d51`.
- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` are byte-identical and point at this release (`6516`).
- Works rooted and rootless (arm64-v8a). Authorised testing only.

*GhatakOSS is a GPL-3.0 fork of StrykerOSS by zalexdev. Upstream features and credits are preserved.*
