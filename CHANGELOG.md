# Changelog

All notable changes to **GhatakOSS** are documented here.

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). GhatakOSS versions use
the upstream version they are based on plus a fork suffix (`<upstream>-ghatak.<n>`).

> GhatakOSS is a fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) by
> [zalexdev](https://github.com/zalexdev) (GPL-3.0). The base app and its feature set are
> upstream's work — see [`NOTICE.md`](NOTICE.md). This file lists **what the fork changed or
> added** on top. A per-change contribution log with commit references lives in
> [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md).

## [6.5.1-ghatak.6] — 2027-01-01

> Version bumped in `app/build.gradle` (`versionCode 6516`), built, signed and published on **1 January 2027, 21:27 IST** via a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml`, ahead of the scheduled target of 15 January 2027, 12:00 IST (retry ticks remain armed and no-op once published). OTA manifests now point at `6.5.1-ghatak.6`. Signed APK `GhatakOSS-6.5.1-ghatak.6.apk` — 99,498,381 bytes, SHA-256 `4a3e5614c9dabab04fdc438562854cb2509b3c014371477ed24567ac17917d51`; release id `506635588`, asset id `984561314`.

### Added
- **Clear update data button** in `Settings → System → Automatic updates`: removes the downloaded
  update APK and any `.part` file, pending/permission/install-notified flags, the cached OTA
  manifest and update notifications; keeps the automatic-updates toggle and, when it is enabled,
  immediately queues a fresh update check. Added `AutoUpdater.clearUpdateData`,
  `ManifestService.clearCache`, `UpdateScheduler.cancelNow`, the `clear_update_button` layout
  entry and English string resources.

## [6.5.1-ghatak.5] — 2027-01-01

> Version bumped in `app/build.gradle` (`versionCode 6515`), built, signed and published on **1 January 2027, 20:54 IST** via a `workflow_dispatch` run of `.github/workflows/release-scheduled.yml`, ahead of the scheduled target of 15 January 2027, 12:00 IST (retry ticks remain armed and no-op once published). OTA manifests now point at `6.5.1-ghatak.5`.

### Added
- **Toolbox hub (Phase 1 — web app testing)** — new drawer entry `Toolbox` opening a hub of five
  Kali web tools, each installed **on demand inside the Debian chroot / rootless VM** (apt, GitHub
  arm64 release or RubyGems). Nothing is bundled in the APK; works rooted and rootless; no USB
  adapter needed.
  - **SQL Injection (`sqlmap`)** — batch mode, level 1–5, risk 1–3, random User-Agent, optional
    POST data / cookie / extra options; confirmed injectable parameters and DBMS appear as
    high/medium findings.
  - **Content Discovery (`ffuf`)** — `FUZZ`-based path/file/vhost fuzzing, wordlist picker backed
    by the built-in **Wordlists** module, extensions, match HTTP codes, threads, follow redirects,
    recursion; hits listed with HTTP status. apt install with automatic GitHub arm64 binary
    fallback.
  - **Web Server Scan (`nikto`)** — host/URL, port, forced TLS, tuning codes and extra options;
    informational header lines filtered out, real findings collected.
  - **Tech Fingerprint (`whatweb`)** — target URL, aggression level (Stealthy / Aggressive /
    Heavy), extra options; technology lines parsed as findings.
  - **WordPress Scan (`wpscan`)** — enumeration presets (`vp,vt,u`, `vp`, `vt`, `u`, `vp,vt,u,cb,dbe`),
    random User-Agent, optional WPScan API token; `[+]` / `[!]` findings parsed. Installed via
    RubyGems with the Ruby toolchain on demand.
- **Generic CLI tool runner UI** (`CliToolFragment`): inline description + step-by-step help,
  install card with live install log and installed/not-installed status, form generated from
  `ToolCatalog` (text, wordlist picker, dropdowns, switches) with validation and remembered inputs,
  Run / Stop controls, LIVE OUTPUT with auto-scroll, severity-coloured FINDINGS with count,
  **Export / share report** (timestamped text report with findings + full transcript through the
  app FileProvider) and Clear output.
- **New toolbox package**: `ToolCatalog` (tools, fields, help, install commands), `ToolEngine`
  (command builders, `AdvancedProcess` runner, per-tool parsers, transcript writer),
  `ToolInstaller` (guest binary probe + install), `ToolboxFragment`, `CliToolFragment`.
- **New layouts/strings**: `fragment_toolbox`, `fragment_cli_tool`, `item_tool_card`,
  `item_finding`, `item_tool_field_text`, `item_tool_field_spinner`, `item_tool_field_switch`,
  `item_spinner_text`; all theme-aware Material 3 attributes so all 24 palettes and dark mode work.
- **Screenshot gallery (UI mockups)**: `docs/screenshots/` with seven clearly-labelled design
  mockups (Toolbox hub, five tool screens, first-time ffuf install) + `README.md` gallery; embedded
  in the main README and release notes. These are mockups, not device captures.
- **Reliable release workflow**: `.github/workflows/release-scheduled.yml` retargeted to **15 Jan
  2027, 12:00 IST** with retry ticks (`*/30 * 15 1 *` UTC, `0 19 14 1 *` UTC), IST-date guard and
  "already published" no-op; `scripts/publish_scheduled_release.py` is environment-driven,
  retry-safe and idempotent; `docs/release-notes-6.5.1-ghatak.5.md`.
  **Published early** on **1 January 2027, 20:54 IST** via `workflow_dispatch` (`dry_run=false`,
  run `53157943482`) ahead of the 15 Jan target — release id `506605304`, APK
  `GhatakOSS-6.5.1-ghatak.5.apk` (99,495,645 bytes, SHA-256
  `60e4fea42fb73c890b28b98de5d9165c523a5be63327e4a5398f0c0445124dec`); the scheduled retry ticks
  now skip as already-published no-ops.

### Changed
- `MainActivity` drawer: one new `Toolbox` row (`toolbox_item`, teal `webscan` icon) opening
  `ToolboxFragment`; drawer spec and fragment mapping updated.
- `app/build.gradle`: `versionName 6.5.1-ghatak.5`, `versionCode 6515`.
- README, CHANGELOG, history, contributions, feature ideas and fork plan updated for Phase 1.
- Corrected the `6.5.1-ghatak.4` record: the 1 Jan cron trigger was dropped by GitHub, and the
  release was completed by a manual `workflow_dispatch` of the scheduled workflow after publisher
  fixes (not by the cron).

### Verified
- GitHub Actions **Android CI** passed on `21f39d7` (run `53156503302`) and `e2e922f` (run
  `53157100300`); the release workflow run `53157943482` built and signed the release APK
  (`assembleRelease`, `apksigner verify`) and published `v6.5.1-ghatak.5` + updated both OTA
  manifests on 1 Jan 2027, 20:54 IST. The APK's SHA-256/size above match the release asset and
  both manifests. (No device/emulator run was available; Toolbox mockups are design images.)

## [6.5.1-ghatak.4] — 2027-01-01

> Version bumped in `app/build.gradle` (`versionCode 6514`) and scheduled for **1 January 2027,
> 12:00 IST** in `.github/workflows/release-scheduled.yml`. GitHub silently dropped the scheduled
> cron trigger, so the workflow was started with `workflow_dispatch` (run `53152668800`) after two
> publisher fixes (`7c4674d` decode raw upload response; `e9d3069` multi-argument logger); it built,
> signed and published `v6.5.1-ghatak.4` and updated both OTA manifests on 1 January 2027.

### Added
- **24 colour-palette themes (Concept G · Soft UI / Claymorphism)**: `Settings → Appearance & Soft UI
  themes` opens a clay gallery with 24 palettes, each with dedicated light and dark Material 3 tonal
  roles (primary/containers, secondary, tertiary, surfaces/containers, outlines, inverse, ripple):
  Mint Clay (default), Peach Clay, Lavender Cloud, Sky Putty, Rose Quartz, Butter Cream, Sage Garden,
  Coral Reef, Ocean Foam, Lilac Mist, Apricot Sand, Matcha Latte, Blueberry Milk, Strawberry Mochi,
  Pistachio, Cotton Candy, Terracotta, Glacier, Honeycomb, Orchid, Sea Salt, Ember, Graphite,
  Midnight Neon. Tapping a card applies the palette instantly across the app.
- **Neon GhatakOSS Cyber Emblem**: new app icon set (adaptive foreground + deep-dark adaptive
  background, round and legacy mipmaps at every density), Play Store icon, About hero, Welcome
  slide, drawer header logo and a new toolbar brand mark.
- **Creator credits in the app**: About gains a *Creator & maintainer* section with **Sharat S
  Unnithan** and GitHub, LinkedIn, YouTube and Instagram cards; new `Links.AUTHOR_*` constants
  and vector icons.
- **`ui-designs/` archive**: all 10 reviewed Material 3 concepts (A–J) with HTML source,
  full-resolution light + dark PNGs, a clickable `index.html` gallery, `selected-concept-g.png`
  and a README documenting every direction.
- **Scheduled release automation**: `.github/workflows/release-scheduled.yml` (cron `30 6 1 1 *`
  UTC = 12:00 IST, 1 Jan 2027 date guard, workflow_dispatch dry-run), `scripts/publish_scheduled_release.py`
  (creates release `v6.5.1-ghatak.4`, uploads `GhatakOSS-6.5.1-ghatak.4.apk`, updates both OTA
  manifests byte-identically, README/CHANGELOG/history/contributions), and
  `docs/release-notes-6.5.1-ghatak.4.md`.

### Changed
- **Soft UI / Claymorphism styling** applied in the real app: 24–28dp clay card radii, pill-shaped
  hero/quick actions, tonal surface containers, floating navigation bar and dark/light surfaces
  driven by palette roles.
- `GhatakThemeManager.apply(this)` is called before `super.onCreate()` in all nine GhatakOSS
  activities (including floating-dialog and immersive themes), so the chosen palette follows the
  user everywhere and persists in `ghatak_ui` preferences.
- 92 XML layouts plus `dash_hero_bg`, `dash_card_bg`, `settings_icon_bg`, `dash_count_bg`,
  `settings_value_chip_bg`, `dash_social_bg` and `styles.xml` now resolve accents/surfaces through
  Material 3 theme attributes (`?attr/colorPrimary`, `?attr/colorSurface*`,
  `?attr/colorPrimaryContainer`, etc.) instead of hardcoded colours, so every palette recolours
  the real UI.
- Version bumped to `6.5.1-ghatak.4` (`versionCode 6514`); README, NOTICE, history and
  contributions document the new work and the scheduled release. Upstream GPL-3.0 attribution
  to StrykerOSS by zalexdev is unchanged.

### Verified
- GitHub Actions **Android CI** (run `51989580437`, `224c272`) and the **scheduled-release
  dry-run** (run `51989606071`, `224c272`) both pass; the dry-run release APK is signed with the
  existing GhatakOSS certificate (`5a307644…7634`) and `apksigner verify` succeeds, with publishing
  skipped and both OTA manifests left on `6.5.1-ghatak.3` until 1 Jan 2027, 12:00 IST.

## [Unreleased]

### Added
- **`history/` daily development log**: one dated file per day (`history/YYYY-MM-DD.md`)
  recording the exact time (IST), type, feature/change description and commit hash for every
  fork contribution, with a styled index (`history/README.md`), release timeline and
  `TEMPLATE.md`; README now highlights the history via a badge row and a "Development history"
  section.
- **Brand logo & app icon** from the maintainer's original "GhatakOSS" emblem artwork
  (soldier with green visor, Indian flag patch, "Pentest • Exploit • Secure — by Sharat S
  Unnithan"): launcher icon derived from the helmet/visor crop — adaptive icon
  (`ic_ghatak_fg.png` + green `ic_ghatak_bg.xml`), legacy square/round mipmaps at all densities
  — full poster (`ghatak_logo.png`) on the Welcome slide and in the About hero card; white mark
  (`ic_ghatak_mark.png`) in the drawer header. **Logo artwork by Sharat S Unnithan** (see
  `NOTICE.md` § Brand artwork).
- About screen: **"Upstream project" credit card** linking to StrykerOSS by zalexdev, plus
  GhatakOSS-specific link labels.

### Changed
- All user-facing links now point to the fork: About links (docs, source, releases, issues),
  account GitHub card, terminal "Project on GitHub" row and help link, terminal error hint.
  Upstream is referenced only as attribution (`Links.UPSTREAM`, About credit card).
- About pill "Root Powered" → **"Rooted + Rootless"**; footer credits upstream ("a fork of
  StrykerOSS by zalexdev"); Chinese strings updated to match.

### Planned
- First new fork features — candidates in `docs/FEATURE_IDEAS.md`

---

## [6.5.1-ghatak.3] — 2026-12-26

Based on StrykerOSS 6.5.1 (`4a4db4f` release build).

### Added
- **Automatic self-update pipeline** (`ota/AutoUpdater.java`): GhatakOSS now checks the OTA
  manifest on every app start and every **15 minutes** in the background (WorkManager,
  network-connected), **downloads new releases automatically**, verifies them against the
  manifest SHA-256 and installs them.
  - Rooted devices: silent install via `su` + `pm install -r` (staged in `/data/local/tmp`) —
    no prompt, the app is replaced in place.
  - Non-root / rootless devices: after a one-time "Install unknown apps" permission, the
    system installer is launched automatically when the download completes or when the app is
    next in the foreground; a high-priority "Update ready to install" notification is also
    posted. Android does not allow fully silent installs without root.
  - Partial downloads resume via HTTP Range; failed downloads are discarded and retried.
- **Settings → System → Automatic updates** switch (on by default, `ota_auto_update`) with
  EN + ZH strings. Turning it off restores the original manual update dialog
  (Update / Later / Skip this version).

### Changed
- `UpdateManager.checkAndPrompt` routes to `AutoUpdater` when automatic updates are enabled;
  `NotificationPoller.poll` now returns the manifest so the worker reuses it.
- `UpdateScheduler` uses the 15-minute minimum periodic interval and adds `runNow()` for an
  immediate check on app start or when the toggle is switched back on.
- Version `6.5.1-ghatak.3` (`versionCode 6513`).

---

## [6.5.1-ghatak.2] — 2026-12-26

Based on StrykerOSS 6.5.1 (`06a8d4d` release build).

### Changed
- **Complete rename from Stryker to GhatakOSS**: home header ("GhatakOSS"), launch/splash
  title, themes, colors, styles, resource IDs, Java/Kotlin packages (`com.stryker.*` →
  `com.ghatak.*`), native JNI symbols, terminal shell (`ghatak-ch`), bundled scripts
  (`ghatak-agentd`, `ghatak-ptyd`, `ghatak_profile.sh`) and guest-core bundle.
- Host runtime paths moved to `/data/local/ghatakoss` and `/sdcard/GhatakOSS` with automatic
  migration from the old `/data/local/stryker` and `/sdcard/Stryker` directories.
- OTA manifest moved to `ghatak_manifest.json`; `stryker_manifest.json` kept in sync for
  already-installed `6.5.1-ghatak.1` clients.
- Signing Gradle properties renamed to `GHATAK_RELEASE_*`.

### Kept for runtime compatibility
- Guest-side names baked into the mirrored upstream rootfs/chroot/initrd remain as aliases
  (`/sdcard/Stryker`, `strykershare` 9p tag, `/stryker-init`, `stryker.share=`,
  `stryker.rootless=1`, `/usr/local/lib/stryker/systemctl`, `/etc/stryker_profile.sh`),
  because rebuilding/mirroring those 600 MB+ binary assets is tracked separately.
- Upstream copyright and "based on StrykerOSS by zalexdev" attribution remain in About,
  `NOTICE.md`, `README.md`, `CHANGELOG.md`, `LICENSE` and `THIRD-PARTY-NOTICES.md`.

---

## [6.5.1-ghatak.1] — initial fork release (2026-12-23)

Based on StrykerOSS 6.5.1 (upstream `main` @ `7590566`).

### Changed
- **Rebrand**: app renamed to **GhatakOSS**; package / `applicationId` / namespace changed from
  `com.zalexdev.stryker` to `com.sharat.ghatakoss` (Java/Kotlin sources, resources, manifest,
  Gradle files, ProGuard rules, JNI symbol, and the app-data path inside shell assets).
- Display name and in-app brand mentions updated to GhatakOSS (English + Chinese strings).
- Gradle root project renamed to `GhatakOSS`.
- **Own update channel**: OTA manifest and runtime download URLs (`StrykerEndpoints.java`,
  `stryker_manifest.json`) now point at our own GitHub repo/releases instead of upstream's.
- Base version bumped to `6.5.1-ghatak.1` (`versionCode 6511`) so fork releases are distinct
  from upstream builds.

### Added
- `README.md` rewritten for the fork; `NOTICE.md` with attribution and GPL-3.0 duties.
- `docs/FORK_PLAN.md` — architecture map, rebrand checklist, roadmap, publishing checklist.
- `docs/CONTRIBUTIONS.md` — running log of fork-specific contributions with commits.
- `docs/FEATURE_IDEAS.md` — prioritized backlog of new features.
- `CHANGELOG.md` — this file.

### Build / CI
- Android CI workflow now uploads built APK artifacts (`ghatakoss-apk-<run>`), retained 14 days.
- Runtime assets (chroot + rootless VM images) mirrored into our own GitHub Releases
  (`rootless-650`, `rootless-main`, `chroot-650`) with identical filenames and SHA-256 checksums
  as upstream, so verified in-app downloads keep working.

### Kept from upstream (unchanged for now)
- Runtime data paths `/data/local/stryker/release` and `/sdcard/Stryker/*` (the upstream rootfs
  hard-codes them; renaming is planned after we own the rootfs build).
- `com.stryker.terminal` embedded-terminal namespace, `STRYKER_RELEASE_*` signing property names,
  and internal resource names such as `@color/stryker_*`.
- All feature modules and the complete staging feature set.

---

## Template for future entries

```markdown
## [6.5.1-ghatak.2] — YYYY-MM-DD

### Added
- New feature …

### Changed
- Improved …

### Fixed
- Bug … (#issue)

### Removed
- Deprecated …
```
