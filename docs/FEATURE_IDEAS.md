# GhatakOSS — Feature Ideas & Backlog

Ideas for features **we** can add on top of StrykerOSS. Nothing here is implemented yet.
Sizes: **S** ≈ a day, **M** ≈ a few days, **L** ≈ 1–2 weeks (rough, for one developer).
"Rootless" = works on a non-rooted phone using the QEMU/UML VM; "root" = needs a rooted device
and/or extra hardware (monitor-mode adapter, gadget-capable USB kernel).

> Upstream already provides: WiFi scan/deauth/WPS, handshake capture + Hashcat cracking, BLE
> WhisperPair, Nmap, Nuclei, Metasploit, Hydra, SearchSploit, Arsenal hub, HID/DuckyScript, USB
> Arsenal, MAC changer, GeoMac, VNC desktop, cameradar, wordlists, rootless VM, core manager.
> Our ideas should make it *nicer to use and more useful*, not duplicate those.

---

## My top 5 picks (best value-to-effort, and they fit a non-rooted phone)

| # | Idea | Size | Rootless? | Why |
| --- | --- | --- | --- | --- |
| 1 | **Root/rootless feature badges + engine status card** | S–M | ✅ | Many modules silently need root or specific hardware. Show a clear "Requires root" / "Needs monitor-mode adapter" label and a dashboard card showing which engine is running (QEMU VM / UML / chroot), disk/RAM/port status. This is the #1 source of confusion for users like your friends on normal phones. |
| 2 | **UI restyle: icon, color theme, dashboard, onboarding** | M | ✅ | Makes the fork visibly *GhatakOSS*, not just a renamed Stryker. New palette, app icon, onboarding art, drawer header, About/credits screen. |
| 3 | **Scan history + diff** | M | ✅ | Save Nmap/Nuclei results, browse past scans, and show "new / gone / changed" hosts & findings between two runs. Very useful for repeat testing. |
| 4 | **Engagement workspace + report export** | L | ✅ | Name a project/engagement, attach hosts, findings, handshakes, payloads; export a single Markdown/HTML report (print to PDF via Android WebView). The feature users would actually show a client/teacher. |
| 5 | **Quick actions + saved scan presets** | S–M | ✅ | Home-screen shortcuts ("Scan my network", "Web scan", "Open terminal") and reusable Nmap/Nuclei/Hydra presets, so users don't retype arguments every time. |

---

## Full backlog by theme

### A. Usability & onboarding (rootless-friendly)
- **Engine & capability status panel** (S–M): active engine, VM boot stage, storage/RAM, ports,
  one-tap "Repair / Restart engine", copy diagnostics.
- **Feature availability badges** (S–M): each module card shows `Rootless OK`, `Requires root`,
  `Needs USB WiFi adapter`, `Needs gadget kernel`.
- **Guided first-run setup** (S): after install, detect root → recommend best engine → estimate
  download size & free space → Wi-Fi-only download option → progress with resume.
- **Resumable / verified downloads** (M): pause/resume large rootfs downloads, show speed/ETA,
  pre-check free storage, clear error messages.
- **App shortcuts / quick actions** (S): long-press launcher → Scan LAN, Open terminal, Nuclei
  scan, Handshakes.
- **Dashboard customization** (M): reorder/hide cards, pin favourites, live stats.
- **Backup & restore** (M): export/import settings, saved networks, handshake metadata, custom
  arsenal entries, wordlists list (zip with checksum).

### B. Pentest workflow features
- **Scan history & diff** (M): list saved Nmap/Nuclei runs, open full report, compare two runs.
- **Engagement workspace** (L): project container tying hosts, findings, handshakes, payloads,
  notes and scan history together.
- **Report export** (M–L): one-click Markdown/HTML report per engagement, printable to PDF;
  optional template/branding; zip of evidence files.
- **Scan presets** (S–M): saved profiles for Nmap/Nuclei/Hydra/Metasploit arguments; one-tap run.
- **Scheduled scans** (M): WorkManager job runs a chosen preset when on Wi-Fi/charging and posts
  a notification with the result summary.
- **Wordlist manager** (M): browse installed lists, download well-known wordlists with SHA-256
  verification, free-space hints, delete/rename.
- **Arsenal packs** (M): downloadable/importable bundles of custom exploit/scanner entries with
  checksums and author metadata.
- **Activity timeline** (M): unified feed of "scan finished / handshake captured / crack done /
  update installed" across modules.
- **Global search / command palette** (M): jump to any module, saved host, or preset.

### C. UI / branding / polish
- **New visual identity** (M): logo/icon set, accent palette, typography, rounded cards, dark
  and light themes, refreshed onboarding slides, About screen with our credits + upstream credit.
- **Theme engine** (S–M): choose accent colour / AMOLED dark / follow system, persisted.
- **Terminal comfort** (M): font size, colour scheme, copy/paste improvements, saved command
  snippets, tabs.
- **Localization** (M): Malayalam / Hindi / other languages alongside English (upstream has EN +
  partial ZH). Great differentiator for your friends.
- **Better empty/error states** (S): friendlier messages ("No capture yet — here's how").

### D. Platform, reliability & community
- **In-app update channel** (S): show fork version, "Check for update" against our releases,
  view changelog, download our APK (reuses upstream's verified OTA base).
- **Crash / log export** (S): one-tap "share diagnostics" (logs only, no credentials) to report
  bugs.
- **Rootless engine picker & tuning** (M): compare QEMU vs UML, CPU/RAM budget, choose port
  offsets when defaults are taken.
- **In-app FAQ / docs browser** (S–M): offline "Works rootless / needs root" table, setup guides
  for USB WiFi adapters, troubleshooting.
- **Feedback & issue templates** (S): GitHub issue forms and release checklist.

---

## Suggested sequence

1. **Finish release v6.5.1-ghatak.1** — CI green, APK artifact, GitHub Release, mirrored assets,
   CONTRIBUTIONS/CHANGELOG in place (in progress).
2. **Milestone v6.5.2-ghatak.2 — "Clarity"**: engine/capability status panel, rootless badges,
   remaining brand cleanup, app icon, About screen.
3. **Milestone v6.6-ghatak.3 — "Workflow"**: scan history + diff, scan presets, quick actions.
4. **Milestone v6.7-ghatak.4 — "Reports"**: engagement workspace + report export.
5. Later: wordlist manager, themes, localisation, scheduled scans, Arsenal packs.

Keep each new module self-contained under `com.sharat.ghatakoss.<module>` and reuse
`Core.java`/`AdvancedProcess` helpers so future upstream merges stay manageable.
