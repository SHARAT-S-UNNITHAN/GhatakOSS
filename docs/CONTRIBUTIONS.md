# GhatakOSS — Contributions & Fork Changes Log

GhatakOSS is a fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) by
[zalexdev](https://github.com/zalexdev) and contributors (GPL-3.0). This file records **who
did what in the fork**, so our own work is clearly visible and verifiable next to upstream's.

- **Upstream base**: StrykerOSS 6.5.1, commit `7590566` — all 95 commits before ours are upstream's.
- **Fork maintainer**: Sharat S Unnithan ([@SHARAT-S-UNNITHAN](https://github.com/SHARAT-S-UNNITHAN))
- **Fork repo**: <https://github.com/SHARAT-S-UNNITHAN/GhatakOSS>
- **Fork started**: 2026-12-23

**Brand artwork**: the GhatakOSS logo/emblem artwork is the maintainer's own work — full poster used unchanged on Welcome + About; launcher icon derived from its helmet/visor crop (see `NOTICE.md` § Brand artwork).

Every change made in this fork is a normal git commit in this repository — the commit history is
the proof. User-facing changes are also listed in [`CHANGELOG.md`](../CHANGELOG.md).

---

## Contribution log

| # | Date | Area | What was done | Where | Commit |
| --- | --- | --- | --- | --- | --- |
| 1 | 2026-12-23 | Rebrand | Renamed package/app ID `com.zalexdev.stryker` → `com.sharat.ghatakoss` across 355 files (sources, resources, manifest, Gradle, ProGuard, JNI symbol, shell assets), moved source tree to `com/sharat/ghatakoss`; app/root project name → GhatakOSS; brand strings EN+ZH; rewrite README; add `NOTICE.md`, `docs/FORK_PLAN.md` | repository-wide | `f6177cf` |
| 2 | 2026-12-23 | CI | Android workflow uploads built APK artifacts (`ghatakoss-apk-<run>`) | `.github/workflows/android.yml` | `743ce2d` |
| 3 | 2026-12-23 | Own release channel | Repointed `StrykerEndpoints` + `stryker_manifest.json` to GhatakOSS releases; fork version `6.5.1-ghatak.1` (`versionCode 6511`); mirrored runtime assets into own releases (`rootless-650`, `rootless-main`, `chroot-650`) | `ota/StrykerEndpoints.java`, `stryker_manifest.json`, `app/build.gradle`, GitHub Releases | `ce54846` |
| 4 | 2026-12-23 | Docs | Added `CHANGELOG.md`, `docs/CONTRIBUTIONS.md`, `docs/FEATURE_IDEAS.md`; linked them from README/NOTICE | docs | `022f617` |
| 5 | 2026-12-23 | Brand identity | Maintainer's **GhatakOSS logo artwork** integrated: launcher icon crop + adaptive icon + green bg (`ic_ghatak_fg.png`, `ic_ghatak_bg.xml`, mipmaps), full poster on Welcome slide + About hero card (`ghatak_logo.png`), white mark in drawer; About "Upstream project" credit card; all user-facing links switched to the fork repo (About, `Links.java`, account, terminal module); EN+ZH strings; "Rooted + Rootless" pill | `res/mipmap-*`, `res/drawable*`, `res/layout/*about*`, `res/layout/new_slide_welcome.xml`, `about/AboutFragment.java`, `utils/Links.java`, `account/Account.java`, `terminal/...` | `84d9a71` |
| 6 | 2026-12-23 | Full rename | Removed remaining Stryker branding from UI/code/resources: home header + launch title → GhatakOSS; packages `com.stryker.*` → `com.ghatak.*`; `StrykerLog`/`StrykerApp`/`StrykerEndpoints` → `Ghatak*`; themes/colors/styles/IDs → `ghatak_*`; `stryker-ch` → `ghatak-ch`; host paths → `/data/local/ghatakoss` + `/sdcard/GhatakOSS` with migration; guest-core repacked (`ghatak-agentd`/`ghatak-ptyd`/`ghatak_profile.sh`) with legacy guest aliases kept for mirrored rootfs/chroot; OTA manifest → `ghatak_manifest.json` (legacy `stryker_manifest.json` synced); version `6.5.1-ghatak.2` (`versionCode 6512`) | repository-wide; `images/rootfs` compatibility notes; `ghatak_manifest.json` | `cf5880d` |
| 7 | 2026-12-26 | Auto-update | Added automatic self-update: 15-minute WorkManager checks + check on app start, automatic verified APK download (SHA-256), silent root install via `su` + `pm install -r`, system-installer fallback with high-priority "Update ready to install" notification for non-root, one-time unknown-sources permission flow, `Settings → System → Automatic updates` toggle (default on); manual dialog restored when off; version `6.5.1-ghatak.3` (`versionCode 6513`) | `ota/AutoUpdater.java`, `ota/UpdateManager.java`, `ota/UpdateWorker.java`, `ota/UpdateScheduler.java`, `ota/NotificationCenter.java`, `ota/NotificationPoller.java`, `GhatakApp.java`, `settings/SettingsHomeFragment.java`, `res/layout/settings_main.xml`, `res/values*/strings_ota.xml`, `app/build.gradle` | `4a4db4f` |
| 8 | 2026-12-26 | Docs / history | Added `history/` folder: dated daily development logs (`2026-12-23.md`, `2026-12-24.md`, `2026-12-26.md`) with time (IST), features/changes and commits, styled index + release timeline (`history/README.md`), `TEMPLATE.md`; README badge row, "Development history" highlight table, updated version/layout/links; changelog + contribution instructions updated | `history/*`, `README.md`, `CHANGELOG.md`, `docs/CONTRIBUTIONS.md` | `cbfdfca` |
| 9 | 2026-12-26 | UI design archive | Added `ui-designs/` with all 10 reviewed Material 3 concepts (A–J): self-contained HTML + full-resolution light/dark PNGs, clickable `index.html`/`gallery.html`, shared CSS/JS, `selected-concept-g.png` and a README documenting every direction and the selected Concept G | `ui-designs/*` | `82142f2` |
| 10 | 2026-12-26 | UI / Themes (Concept G) | Implemented **Concept G · Soft UI / Claymorphism**: `GhatakThemeManager` (24 palette descriptors, prefs, `setTheme` before `super.onCreate` in all 9 activities), `AppearanceFragment` clay palette gallery + Settings → Appearance entry, generated `Theme.Ghatak.Palette.P01…P24` + floating-dialog variants and 30 light/dark tonal roles per palette, theme-attribute migration across 92 layouts / 6 drawables / `styles.xml` (puffy clay cards, pill actions, surfaces follow palettes) | `ui/GhatakThemeManager.java`, `ui/AppearanceFragment.java`, `res/values/themes_palettes.xml`, `res/values*/colors_palettes.xml`, `res/layout/*`, `res/drawable/*`, `res/values/styles.xml`, all 9 activities | `82142f2` |
| 11 | 2026-12-26 | Branding / credits | New **Neon GhatakOSS Cyber Emblem** icon set (adaptive foreground + dark adaptive background, round/legacy mipmaps, Play icon, About hero, Welcome slide, drawer header, toolbar mark); About **Creator & maintainer** section with **Sharat S Unnithan** GitHub/LinkedIn/YouTube/Instagram cards (`Links.AUTHOR_*`, new vector icons); README/NOTICE/history credits | `res/mipmap-*`, `res/drawable-*`, `res/drawable-nodpi/ghatak_logo.png`, `images/*`, `about/AboutFragment.java`, `res/layout/fragment_about.xml`, `res/layout/view_creator_link_card.xml`, `utils/Links.java`, `res/values/strings.xml` | `82142f2` |
| 12 | 2026-12-26 | Scheduled release | Version `6.5.1-ghatak.4` (`versionCode 6514`); `.github/workflows/release-scheduled.yml` (cron `30 6 1 1 *` UTC = 1 Jan 2027 12:00 IST, IST date guard, dry-run dispatch, keystore from secrets, build + `apksigner verify` + publish), `scripts/publish_scheduled_release.py` (GitHub release, APK upload, byte-identical OTA manifests, README/CHANGELOG/history/contributions updates), `docs/release-notes-6.5.1-ghatak.4.md`; docs/reports updated | `.github/workflows/release-scheduled.yml`, `scripts/publish_scheduled_release.py`, `app/build.gradle`, `docs/release-notes-6.5.1-ghatak.4.md`, `README.md`, `CHANGELOG.md`, `NOTICE.md`, `history/*` | `82142f2` |
| 13 | 2026-12-26 | Fix / CI | Follow-up fixes found by GitHub Actions cloud builds: `android:colorBackground` in palette overlay styles, `colorPrimary_contrast` → `colorPrimary`, `colorOnPrimary` for text/tints on primary buttons, AppCompat/Material `R.attr` split in `AppearanceFragment` (`224c272`; intermediate `9247549`, `4ddc788`, `4ceb391`) | `res/values/themes_palettes.xml`, `res/layout/*`, `ui/AppearanceFragment.java` | `224c272` |
| 14 | 2027-01-01 | Toolbox (Phase 1) | Added **Toolbox** hub + five web app testing tools installed on demand inside the chroot/rootless VM: SQL Injection (`sqlmap`), Content Discovery (`ffuf`, apt + GitHub arm64 fallback), Web Server Scan (`nikto`), Tech Fingerprint (`whatweb`), WordPress Scan (`wpscan`, RubyGems). New `toolbox` package (`ToolCatalog`, `ToolEngine`, `ToolInstaller`, `ToolboxFragment`, `CliToolFragment`), 8 layouts, strings; inline help, generated config forms, wordlist picker, live output, severity findings, report export; drawer `Toolbox` row | `app/src/main/java/com/sharat/ghatakoss/toolbox/*`, `MainActivity.java`, `res/layout/fragment_toolbox.xml`, `fragment_cli_tool.xml`, `item_tool_*.xml`, `item_finding.xml`, `drawer_content.xml`, `res/values/strings.xml` | `71fbac4` |
| 15 | 2027-01-01 | Release tooling | Scheduled release retargeted to **15 Jan 2027 12:00 IST** with primary cron + retry ticks, IST-date guard and already-published no-op; `publish_scheduled_release.py` made env-driven, retry-safe and idempotent; version `6.5.1-ghatak.5` (`6515`); release notes `.5`; fixed `.4` record (GitHub dropped 1 Jan cron; released via manual dispatch run `53152668800` after fixes `7c4674d`, `e9d3069`) | `.github/workflows/release-scheduled.yml`, `scripts/publish_scheduled_release.py`, `app/build.gradle`, `docs/release-notes-6.5.1-ghatak.5.md`, `README.md`, `CHANGELOG.md`, `history/*`, `docs/*` | see `git log` |
| 16 | 2027-01-01 | Docs & images | UI mockup gallery `docs/screenshots/` (7 PNGs + README), README Toolbox section with capabilities table and images, CHANGELOG `.5`, history rows, FEATURE_IDEAS/FORK_PLAN updated | `docs/screenshots/*`, `README.md`, `CHANGELOG.md`, `history/2027-01-01.md`, `history/README.md`, `docs/FEATURE_IDEAS.md`, `docs/FORK_PLAN.md` | see `git log` |
| 17 | 2027-01-01 | Updates UI | Added **Clear update data** button under Settings → System → Automatic updates: clears downloaded update APK/`.part`, pending/permission/notification flags, cached manifest and update notifications, cancels queued check and re-checks immediately when auto-update is on; English strings only; published as `v6.5.1-ghatak.6` on 1 Jan 2027 | `ota/AutoUpdater.java`, `ota/ManifestService.java`, `ota/UpdateScheduler.java`, `settings/SettingsHomeFragment.java`, `res/layout/settings_main.xml`, `res/values/strings_ota.xml`, `app/build.gradle` | see `git log` |
| 18 | 2027-01-01 | Release | **`v6.5.1-ghatak.5` built, signed and published** via `workflow_dispatch` (`dry_run=false`, run `53157943482`) of `.github/workflows/release-scheduled.yml` on `e2e922f` at **20:54 IST**, ahead of the 15 Jan 2027 12:00 IST target; APK asset uploaded, both OTA manifests set to `6.5.1-ghatak.5` (`versionCode 6515`) byte-identically, README/CHANGELOG/history/release notes/contributions updated; later docs sweep made all logs and release bodies reflect the actual 1 Jan publication (scheduled retry ticks now no-op) | `ghatak_manifest.json`, `stryker_manifest.json`, `README.md`, `CHANGELOG.md`, `history/*`, `NOTICE.md`, `docs/*`, `docs/release-notes-6.5.1-ghatak.5.md` | `c1755b9`, `2be988f`, `2d57420`, `fb33682` |
| 19 | 2027-01-01 | Release | **`v6.5.1-ghatak.6` built, signed and published** via `workflow_dispatch` (`dry_run=false`, run `53161781232`) of `.github/workflows/release-scheduled.yml` at **21:27 IST** — signed APK `GhatakOSS-6.5.1-ghatak.6.apk` (99498381 bytes, SHA-256 `4a3e5614c9dabab04fdc438562854cb2509b3c014371477ed24567ac17917d51`), release id `506635588`, asset id `984561314`; both OTA manifests updated byte-identically to `6.5.1-ghatak.6` (`versionCode 6516`); README/CHANGELOG/history/CONTRIBUTIONS/release notes updated; retry ticks remain armed and no-op | `ghatak_manifest.json`, `stryker_manifest.json`, `README.md`, `CHANGELOG.md`, `history/*`, `docs/CONTRIBUTIONS.md`, `docs/release-notes-6.5.1-ghatak.6.md` | see `git log` |

### What is upstream's vs. ours

| Category | Owner |
| --- | --- |
| Original app, feature modules, rootless QEMU/UML engine, chroot setup, UI design, all inherited features | **Upstream — zalexdev & StrykerOSS contributors** (GPL-3.0) |
| Package/name rebrand, own update/release channel, CI artifacts, docs, versioning | **GhatakOSS fork** (this log) |
| Any new feature, UI restyle, bug fix, translation added later | **Recorded per-entry in this log + `CHANGELOG.md`** |

---


## 2027-01-01 — Toolbox Phase 1 + v6.5.1-ghatak.5 (published 1 Jan 2027, 20:54 IST)

- `app/src/main/java/com/sharat/ghatakoss/toolbox/` — `ToolCatalog`, `ToolEngine`, `ToolInstaller`,
  `ToolboxFragment`, `CliToolFragment`; drawer `toolbox_item` wiring in `MainActivity.java`.
- New layouts (`fragment_toolbox.xml`, `fragment_cli_tool.xml`, `item_tool_card.xml`,
  `item_finding.xml`, `item_tool_field_text.xml`, `item_tool_field_spinner.xml`,
  `item_tool_field_switch.xml`, `item_spinner_text.xml`) and strings.
- `docs/screenshots/` — 7 clearly-labelled UI mockups + gallery README (mockups, not device captures).
- Release workflow + script retargeted to 15 Jan 2027 12:00 IST with retry ticks and idempotent
  publishing; `.4` record corrected (manual dispatch after GitHub dropped cron).
- **`v6.5.1-ghatak.5` was then published early on 1 Jan 2027 at 20:54 IST** via `workflow_dispatch`
  (`dry_run=false`, run `53157943482`) on `e2e922f`, ahead of the 15 Jan target: signed APK
  `GhatakOSS-6.5.1-ghatak.5.apk` (99495645 bytes, SHA-256
  `60e4fea42fb73c890b28b98de5d9165c523a5be63327e4a5398f0c0445124dec`), release id `506605304`,
  asset id `984413150`; both OTA manifests now point at `6515`. The 15 Jan retry ticks remain armed
  and skip as already-published no-ops. Logs and docs updated to record the real publication date.

---

## How to record new contributions

When you (or I) add something to the fork, do four things in the **same** commit(s):

1. **Commit message** says what and why, e.g. `feat(dashboard): add scan history card`.
2. **`CHANGELOG.md`** → add a bullet under `## [Unreleased]` in the right category
   (`Added` / `Changed` / `Fixed` / `Removed`).
3. **This file** → add a row to the table above with the date, area, short description, files
   touched and the commit hash (short SHA).
4. **`history/YYYY-MM-DD.md`** → add a row with the time (IST), type, what was implemented or
   changed, and the commit hash; link a new day from [`history/README.md`](history/README.md)
   (template: [`history/TEMPLATE.md`](history/TEMPLATE.md)).

That way anyone (including you, recruiters, collaborators) can see exactly what the fork added
and click through to the commits.

### Contribution log template

| # | Date | Area | What was done | Where | Commit |
| --- | --- | --- | --- | --- | --- |
| — | YYYY-MM-DD | UI / feature / fix | Short description | files / modules | `abc1234` |

### Recognition tips

- Keep your commits authored with your GitHub identity (`SHARAT-S-UNNITHAN`) so GitHub attributes
  them to your profile.
- Release notes for every version should mention both: *"based on StrykerOSS by zalexdev"* and
  *"new in this release: …"* (your changes).
- Keep `LICENSE` and `NOTICE.md` intact — they protect both upstream's credit and yours.

## 2027-01-01 — v6.5.1-ghatak.4 (released via manual dispatch after GitHub dropped cron)

- `.github/workflows/release-scheduled.yml`, `scripts/publish_scheduled_release.py` — 1 Jan 2027 12:00 IST build/sign/release/manifest automation; GitHub's scheduler dropped the `30 6 1 1 *` cron, so it was dispatched manually (run `53152668800` on `e9d3069`) after fixes `7c4674d` and `e9d3069`.
- Published APK `GhatakOSS-6.5.1-ghatak.4.apk` (99466606 bytes, SHA-256 `7f6191bc8d9cea6b65c913cedf4bb082a3431064f35721b82204ccb0f8d4360b`).

## 2027-01-01 — v6.5.1-ghatak.5 (release, published 20:54 IST via workflow_dispatch)

- Published signed APK `GhatakOSS-6.5.1-ghatak.5.apk` (99495645 bytes, SHA-256 `60e4fea42fb73c890b28b98de5d9165c523a5be63327e4a5398f0c0445124dec`); release id `506605304`, asset id `984413150`.
- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` updated byte-identically to `6.5.1-ghatak.5` (`versionCode 6515`); README, CHANGELOG, history and release notes updated.
- Built, signed, uploaded and documented by `.github/workflows/release-scheduled.yml` + `scripts/publish_scheduled_release.py` (`workflow_dispatch`, `dry_run=false`, run `53157943482` on `e2e922f`, 1 Jan 2027 20:54 IST), ahead of the workflow's 15 Jan 2027 12:00 IST scheduled target; the scheduled retry ticks stay armed and skip as already-published no-ops.

## 2027-01-01 — v6.5.1-ghatak.6 (release, published 21:27 IST via workflow_dispatch)

- Published signed APK `GhatakOSS-6.5.1-ghatak.6.apk` (99498381 bytes, SHA-256 `4a3e5614c9dabab04fdc438562854cb2509b3c014371477ed24567ac17917d51`); release id `506635588`, asset id `984561314`.
- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` updated byte-identically to `6.5.1-ghatak.6` (`versionCode 6516`); README, CHANGELOG, history, contributions and release notes updated.
- Built, signed, uploaded and documented by `.github/workflows/release-scheduled.yml` and `scripts/publish_scheduled_release.py` (workflow_dispatch 1 Jan 2027 21:27 IST, run `53161781232` on `6a1ac99`), ahead of the workflow's 15 January 2027, 12:00 IST scheduled target; the scheduled retry ticks stay armed and skip as already-published no-ops.
