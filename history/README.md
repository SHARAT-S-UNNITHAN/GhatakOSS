# 📜 GhatakOSS — Development History

<p align="center">
  <img alt="Daily log" src="https://img.shields.io/badge/daily%20log-updated%20with%20every%20change-0f766e?style=for-the-badge&logo=gitbook&logoColor=white">
  <img alt="Latest release" src="https://img.shields.io/badge/latest-6--5--1-ghatak--6-22c55e?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Latest release 1 Jan 2027" src="https://img.shields.io/badge/latest--1%20Jan%202027-22c55e?style=for-the-badge&logo=githubactions&logoColor=white">
  <img alt="Fork of StrykerOSS" src="https://img.shields.io/badge/fork%20of-StrykerOSS%206.5.1-8b5cf6?style=for-the-badge&logo=github&logoColor=white">
</p>

> **What this folder is:** a dated, developer-facing log of everything implemented in the
> GhatakOSS fork — feature by feature, change by change, with the exact date, time (IST,
> UTC+05:30) and commit for each one. Upstream StrykerOSS credit and the GPL-3.0 license are
> preserved in [`LICENSE`](../LICENSE), [`NOTICE.md`](../NOTICE.md) and the in-app About screen.

---

## ⚡ At a glance

| | |
| --- | --- |
| 🚀 Fork started | **23 Dec 2026**, 22:36 IST (`f6177cf`) |
| 🏷️ Latest release | **`v6.5.1-ghatak.6`** — 1 January 2027, 21:27 IST (Clear update data button, via `workflow_dispatch`) |
| 📦 Releases shipped | **6** — `v6.5.1-ghatak.1` → `v6.5.1-ghatak.2` → `v6.5.1-ghatak.3` → `v6.5.1-ghatak.4` → `v6.5.1-ghatak.5` → `v6.5.1-ghatak.6` |
| 🆕 Latest feature | **Clear update data button** for automatic updates — clears the downloaded APK/partial file, pending flags, cached manifest and update notifications, then re-checks immediately when auto-update is on (`v6.5.1-ghatak.6`) |
| 📈 Fork commits logged | **37+** fork commits (23 Dec 2026 – 1 Jan 2027, ongoing; `v6.5.1-ghatak.5` at `c1755b9` + docs updates) |
| 📱 App | `com.sharat.ghatakoss` · arm64-v8a · rooted **and** rootless |

---

## 🗓️ Daily logs

| Date | Log | Headline |
| --- | --- | --- |
| **1 Jan 2027** | [`2027-01-01.md`](2027-01-01.md) | **`v6.5.1-ghatak.4`** — Concept G Soft UI, 24 palettes, Neon emblem, creator credits, UI design archive (published via `workflow_dispatch` after GitHub dropped the cron); later that day **Toolbox Phase 1** built and **`v6.5.1-ghatak.5`** released at 20:54 IST via `workflow_dispatch` (`dry_run=false`, run `53157943482`), ahead of the 15 Jan 2027 scheduled target; docs/logs synced to actual publication at 21:03 IST (`2d57420`, `fb33682`); later **`v6.5.1-ghatak.6`** released 21:27 IST via `workflow_dispatch` (`dry_run=false`, **Clear update data button**) and documented |
| **26 Dec 2026** | [`2026-12-26.md`](2026-12-26.md) | Automatic updates (`v6.5.1-ghatak.3`) published; UI design archive + **Concept G Soft UI with 24 palettes**, Neon emblem, creator credits, scheduled `.4` release automation |
| **24 Dec 2026** | [`2026-12-24.md`](2026-12-24.md) | Full GhatakOSS rename of app + guest tooling, logo uploaded to README |
| **23 Dec 2026** | [`2026-12-23.md`](2026-12-23.md) | Fork born: own package, CI artifacts, own release channel + manifest, brand logo/icon, docs, first release |

---

## 🏁 Release timeline

| Date & time (IST) | Version | Highlights | Evidence |
| --- | --- | --- | --- |
| **1 Jan 2027 · 21:27** | **`v6.5.1-ghatak.6`** | **Clear update data button** for automatic updates — removes the downloaded APK/`.part`, pending flags, cached manifest and update notifications, then re-checks immediately when auto-update is on — published by the workflow_dispatch 1 Jan 2027 21:27 IST | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.6) · [`2027-01-01.md`](2027-01-01.md) |
| **1 Jan 2027 · 20:54** | **`v6.5.1-ghatak.5`** | **Toolbox — Phase 1**: sqlmap, ffuf, Nikto, WhatWeb, WPScan with on-demand install, parsed findings and report export — built, signed and published via `workflow_dispatch` (`dry_run=false`, run `53157943482`) of the release workflow, ahead of the 15 Jan 2027 target; scheduled retry ticks now skip as already-published no-ops | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.5) · [`2027-01-01.md`](2027-01-01.md) |
| **1 Jan 2027 · 12:00** | **`v6.5.1-ghatak.4`** | Concept G Soft UI themes (24 palettes), Neon GhatakOSS Cyber Emblem, creator credits, `ui-designs/` archive — scheduled workflow dispatched manually (run `53152668800`) after GitHub dropped the cron trigger | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.4) · [`2027-01-01.md`](2027-01-01.md) |
| **26 Dec 2026 · 22:49** | **`v6.5.1-ghatak.3`** | Automatic self-update pipeline + Settings toggle; manifests point here | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.3) · [`5d61b23`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/commit/5d61b23) |
| **26 Dec 2026 · 20:37** | **`v6.5.1-ghatak.2`** | Release build of the full GhatakOSS rebrand (committed 24 Dec 00:08) + updated manifests | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.2) · [`8ee460c`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/commit/8ee460c) |
| **23 Dec 2026 · 23:34** | **`v6.5.1-ghatak.1`** | First fork release: own package, CI artifacts, own OTA channel, brand artwork | [release](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/tag/v6.5.1-ghatak.1) |

---

## 🧭 How to read an entry

Each daily file is a timeline table:

| Column | Meaning |
| --- | --- |
| **Time (IST)** | When the work was committed / published |
| **Type** | Feature · Brand · OTA · Release · CI · Docs |
| **What was implemented / changed** | Plain-language summary of the fork's own work |
| **Commit** | Short hash linked to the exact change |

## ✍️ Adding a new entry

1. Open (or create) the file for today's date: `history/YYYY-MM-DD.md` (copy [`TEMPLATE.md`](TEMPLATE.md)).
2. Add a row with the current time (IST), type, a one-line summary and the commit hash.
3. Add the commit's date row to the daily log and, if it is a release, add it to the release
   timeline table on this page.
4. Add a line to `CHANGELOG.md` and `docs/CONTRIBUTIONS.md` as usual.

---

*GhatakOSS is a GPL-3.0 fork of [StrykerOSS](https://github.com/zalexdev/strykerapp) by zalexdev. History entries describe fork changes only; inherited features belong to upstream and its contributors.*
