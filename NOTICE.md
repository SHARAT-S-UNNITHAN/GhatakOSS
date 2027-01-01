# NOTICE — Fork attribution

**GhatakOSS** is a modified fork of **StrykerOSS**.

- **Original work**: StrykerOSS — <https://github.com/zalexdev/strykerapp>
  Copyright (C) 2021-2026 zalexdev
  Licensed under the GNU General Public License v3.0 (see [`LICENSE`](LICENSE)).
- **Fork**: GhatakOSS — <https://github.com/SHARAT-S-UNNITHAN/GhatakOSS>
  Copyright (C) 2026 Sharat S Unnithan (SHARAT-S-UNNITHAN) and GhatakOSS contributors
  Licensed under the GNU General Public License v3.0 (GPL-3.0-only).

## What changed in this fork

Included as of `6.5.1-ghatak.5` (released 2027-01-01), relative to upstream commit `7590566`:

- Renamed the Android package / `applicationId` / namespace from `com.zalexdev.stryker` to
  `com.sharat.ghatakoss` (Java/Kotlin sources, resources, manifest, Gradle files, ProGuard rules,
  JNI symbols, and the shell assets that embed the app data path).
- Completed the fork rebrand from Stryker to **GhatakOSS** (`6.5.1-ghatak.2`): launch/home
  title, themes, colors, resource names, embedded terminal packages and shell (`ghatak-ch`),
  guest-core tools (`ghatak-agentd`, `ghatak-ptyd`, `ghatak_profile.sh`) and user-visible strings.
- Repointed the OTA manifest (`ghatak_manifest.json`; legacy `stryker_manifest.json` kept in
  sync for older installs), app self-update URL and runtime downloads (`GhatakEndpoints.java`)
  to this fork's own GitHub repo/releases, and **mirrored the runtime assets** (Debian chroot,
  rootless QEMU/UML VM images) from the upstream releases into our own releases (`chroot-650`,
  `rootless-650`, `rootless-main`) with identical filenames and SHA-256 checksums.
- Bumped the fork version through `6.5.1-ghatak.1` (`versionCode 6511`, 2026-12-23),
  `6.5.1-ghatak.2` (`versionCode 6512`), `6.5.1-ghatak.3` (`6513`, auto-update),
  `6.5.1-ghatak.4` (`6514`, UI themes), and `6.5.1-ghatak.5` (`6515`, Toolbox Phase 1),
  and added APK artifact upload to the CI workflow.
- Rewrote `README.md` for the fork and added `NOTICE.md`, `CHANGELOG.md`, `docs/FORK_PLAN.md`,
  `docs/CONTRIBUTIONS.md` and `docs/FEATURE_IDEAS.md`.

- Added **Concept G · Soft UI / Claymorphism** (24 Material 3 colour-palette themes with light and
  dark tonal roles, selectable under *Settings → Appearance & Soft UI themes*, plus theme-attribute
  layouts/drawables), the **Neon GhatakOSS Cyber Emblem** icon/logo, creator credit cards for
  **Sharat S Unnithan** in the About screen, and the `ui-designs/` archive of all 10 reviewed UI
  concepts (A–J).
- Added **Toolbox — Phase 1** (`6.5.1-ghatak.5`, released 2027-01-01, 20:54 IST): a drawer hub and
  five on-demand Kali web app testing tools (`sqlmap`, `ffuf`, `nikto`, `whatweb`, `wpscan`) inside
  the Debian chroot / rootless VM, in the new `com.sharat.ghatakoss.toolbox` package, with inline
  help, generated forms, wordlist picker, live output, parsed severity findings and report export;
  design mockups in `docs/screenshots/`.
- Release automation lives in `.github/workflows/release-scheduled.yml` and
  `scripts/publish_scheduled_release.py`; it built, signed and published `6.5.1-ghatak.4` and
  `6.5.1-ghatak.5` (the latter on 1 Jan 2027, 20:54 IST via `workflow_dispatch`, ahead of the
  15 Jan 2027 12:00 IST scheduled target — the scheduled retry ticks now skip as already-published
  no-ops). See `CHANGELOG.md`, `history/` and `docs/CONTRIBUTIONS.md`.

Upstream code, the GPL-3.0 `LICENSE`, and `THIRD-PARTY-NOTICES.md` are kept. Host runtime
paths moved to `/data/local/ghatakoss` and `/sdcard/GhatakOSS` with automatic migration from the
old paths. Guest-side names baked into the mirrored upstream rootfs/chroot/initrd
(`/sdcard/Stryker` mountpoint, `strykershare` 9p tag, `/stryker-init`, `stryker.share=`,
`stryker.rootless=1`, `/usr/local/lib/stryker/systemctl`, `/etc/stryker_profile.sh`) remain only
as compatibility aliases until those binary assets are rebuilt from source. Legacy manifest keys
used only by old upstream app versions still reference upstream releases. Per-change credits and
commit references are in [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md).

## Brand artwork

- The **Neon GhatakOSS Cyber Emblem** (neon-green hooded figure with crown, map of India, `>_`
  terminal prompt and "GhatakOSS by Sharat S Unnithan" wordmark) was created by
  **Sharat S Unnithan** in 2026 and is the fork's own brand work. It replaced the earlier
  GhatakOSS poster artwork for the `6.5.1-ghatak.4` release.
- The emblem ships as the full poster
  `app/src/main/res/drawable-nodpi/ghatak_logo.png` (Welcome slide, About hero card, drawer
  header, toolbar mark, Appearance gallery) and as the launcher icon set: adaptive foreground
  `ic_ghatak_fg.png` (all densities), dark `ic_ghatak_bg.xml`, legacy square/round
  `mipmap-*/appicon*.png`, Play icon `appicon-playstore.png`, and `images/ghatak_logo.png` /
  `images/neon_ghatak_emblem.png`. Source artwork: `ui-designs/` and `images/`.
- **Creator credits**: GhatakOSS is created and maintained by **Sharat S Unnithan** —
  [GitHub](https://github.com/SHARAT-S-UNNITHAN) ·
  [LinkedIn](https://www.linkedin.com/in/sharat-s-unnithan-b363852a7) ·
  [YouTube](https://www.youtube.com/@gamersharat) ·
  [Instagram](https://www.instagram.com/gamer_sharat_/). The same links appear in the in-app
  About screen.
- Redistributors of modified builds must keep this attribution and may not present the artwork
  or the GhatakOSS name as their own.

## Your obligations if you redistribute GhatakOSS

The GPL-3.0 requires that you:

1. Keep the copyright notices and the `LICENSE` / `NOTICE.md` / `THIRD-PARTY-NOTICES.md` files.
2. Make the **complete corresponding source code** of the version you distribute available,
   including your modifications, under GPL-3.0 (for example by linking the repository and tag
   that the APK was built from).
3. State that the software is provided **without any warranty**.
4. Do not impose additional restrictions or use the upstream/StrykerOSS or third-party names to
   endorse this fork.

## Disclaimer

This software is provided for **authorized security testing, education and research only**. You
are responsible for complying with all applicable laws and for obtaining explicit permission before
testing any system or device you do not own. The authors accept no liability for misuse.
