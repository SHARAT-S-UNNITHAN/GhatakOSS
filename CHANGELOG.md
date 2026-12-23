# Changelog

All notable changes to **GhatakOSS** are documented here.

Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). GhatakOSS versions use
the upstream version they are based on plus a fork suffix (`<upstream>-ghatak.<n>`).

> GhatakOSS is a fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) by
> [zalexdev](https://github.com/zalexdev) (GPL-3.0). The base app and its feature set are
> upstream's work — see [`NOTICE.md`](NOTICE.md). This file lists **what the fork changed or
> added** on top. A per-change contribution log with commit references lives in
> [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md).

## [Unreleased]

### Added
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

## [6.5.1-ghatak.1] — initial fork release (in preparation)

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
