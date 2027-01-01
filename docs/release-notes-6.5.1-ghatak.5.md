GhatakOSS **6.5.1-ghatak.5** — Toolbox Phase 1: web app testing tools (sqlmap, ffuf, Nikto, WhatWeb, WPScan)

Based on StrykerOSS 6.5.1 by [zalexdev](https://github.com/zalexdev/strykerapp) (GPL-3.0); everything below is GhatakOSS fork-specific work by **Sharat S Unnithan**.

## Toolbox — Kali web tools, on demand

A new **Toolbox** entry in the drawer opens a hub of Phase 1 web application testing tools. Each tool is a real Kali tool installed **on demand inside the Debian chroot / rootless VM** — nothing is bundled in the APK, no root and no USB adapter are needed, and the APK size is unchanged.

| Tool | What it does | Install source |
| --- | --- | --- |
| **SQL Injection** (`sqlmap`) | Detects and exploits SQL injection parameters (GET/POST/cookies) in batch mode with level/risk control; highlights confirmed injectable parameters. | Debian apt |
| **Content Discovery** (`ffuf`) | Directory, file, extension and vhost fuzzing around the `FUZZ` keyword; picks wordlists from the built-in **Wordlists** module; lists every hit with its HTTP status. | Debian apt with automatic GitHub arm64 release fallback |
| **Web Server Scan** (`nikto`) | Misconfigurations, dangerous files, outdated software and known issues with optional tuning codes and forced TLS. | Debian apt |
| **Tech Fingerprint** (`whatweb`) | Identifies CMS, frameworks, servers and versions with selectable aggression level. | Debian apt |
| **WordPress Scan** (`wpscan`) | Enumerates WordPress versions, plugins, themes and users; optional free WPScan API token for vulnerability data. | RubyGems (with Ruby toolchain) |

### What every tool screen gives you

- **Install once, run forever** — the tool card shows whether the binary is already present inside the guest; tapping **Install tool** streams the apt / GitHub / gem log live and turns green when the tool is ready.
- **Guided configuration** — typed fields, dropdowns and switches with sensible defaults (level 1 / risk 1 for sqlmap, match codes 200,204,301,302,307,401,403 for ffuf, aggression 1 for WhatWeb, `vp,vt,u` for WPScan), inline hints and required-field validation. Inputs are remembered per tool.
- **Wordlist picker** — Content Discovery lists wordlists from GhatakOSS Wordlists and fills in the guest path automatically.
- **Live output** — the full command and every output line stream into the LIVE OUTPUT card with auto-scroll and ANSI stripping; **Stop** kills the process cleanly.
- **Parsed Findings** — confirmed results are extracted automatically and colour-coded by severity (sqlmap injectable parameters and DBMS, ffuf hits with status codes, Nikto findings, WhatWeb technology lines, WPScan `[+]` / `[!]` findings) with a running count.
- **Export / share report** — one tap builds a timestamped text report (findings + complete transcript) and shares it via any app using the app FileProvider. **Clear output** resets the screen.
- **Advanced in-app help** — every tool explains what it does and step-by-step how to use it; the hub documents the three-step flow and authorised-testing notice.

## Screenshot gallery (UI mockups)

Because this fork is built in CI without a physical device, the images in [`docs/screenshots/`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/tree/main/docs/screenshots) are **design-accurate UI mockups of the new screens**, not device captures. They show the Toolbox hub, all five tool screens in their installed/running state and the first-time ffuf install flow.

## Release & delivery

- **Published 1 January 2027, 20:54 IST** via a `workflow_dispatch` run (`dry_run=false`, run `53157943482`) of `.github/workflows/release-scheduled.yml` on `e2e922f`, ahead of the workflow's scheduled target of **15 January 2027, 12:00 IST**, so the signed APK could be delivered immediately.
- The 1 Jan 2027 cron trigger for `.4` was silently dropped by GitHub's scheduler (zero scheduled runs); that release was completed via `workflow_dispatch` after fixing the publisher script.
- `.github/workflows/release-scheduled.yml` targets **15 January 2027, 12:00 IST** with primary cron `30 6 15 1 *` UTC plus retry ticks (`*/30 * 15 1 *` UTC and `0 19 14 1 *` UTC) that check the IST date and skip once the manifest already reports `versionCode 6515`. Because `v6.5.1-ghatak.5` is already published, the 15 Jan ticks stay armed and become no-ops.
- `scripts/publish_scheduled_release.py` is fully environment-driven, retry-safe and idempotent (create-or-reuse release, replace APK asset, update both OTA manifests byte-identically, README/CHANGELOG/history/contributions).

## Under the hood

- New package `com.sharat.ghatakoss.toolbox`: `ToolCatalog` (declarative tool/field/help/install catalog), `ToolEngine` (command builder, `AdvancedProcess` runner, per-tool output parsers, transcript writer), `ToolInstaller` (guest binary probe + on-demand install), `ToolboxFragment` (dependency-free hub cards), `CliToolFragment` (generic runner UI).
- New layouts: `fragment_toolbox`, `fragment_cli_tool`, `item_tool_card`, `item_finding`, `item_tool_field_text`, `item_tool_field_spinner`, `item_tool_field_switch`, `item_spinner_text`. Theme-aware Material 3 attributes so all 24 palettes and dark mode work.
- Drawer gains one **Toolbox** row; all five tools live under the hub.

## Release facts

- Version `6.5.1-ghatak.5` (`versionCode 6515`), arm64-v8a, Android 7.0+.
- Published **1 January 2027, 20:54 IST** (ahead of the 15 January 2027, 12:00 IST scheduled target) — GitHub release [`v6.5.1-ghatak.5`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.5), release id `506605304`.
- APK `GhatakOSS-6.5.1-ghatak.5.apk` — **99,495,645 bytes**, SHA-256 `60e4fea42fb73c890b28b98de5d9165c523a5be63327e4a5398f0c0445124dec`, built and signed by the release workflow and verified with `apksigner verify`.
- Rooted chroot and rootless VM both supported; the on-demand tools install inside the guest on first use.
- OTA manifests `ghatak_manifest.json` and `stryker_manifest.json` are byte-identical and point at this release (`6515`); the 15 Jan retry ticks skip as already-published no-ops.
- Authorised testing only.

*GhatakOSS is a GPL-3.0 fork of StrykerOSS by zalexdev. Upstream features and credits are preserved.*
