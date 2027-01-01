# GhatakOSS — Feature Ideas & Backlog

Ideas for features **we** can add on top of StrykerOSS. Phase 1 (Toolbox) is shipped; the rest is backlog.

Sizes: **S** ≈ a day, **M** ≈ a few days, **L** ≈ 1–2 weeks (rough, for one developer).
"Rootless" = works on a non-rooted phone using the QEMU / UML VM; "root" = needs a rooted device
and/or extra hardware (monitor-mode USB Wi-Fi adapter, gadget-capable USB kernel).

---

## Phase plan for new Kali-style tools (agreed 2026-12-26)

- **Phase 1 — Web app testing (implemented and released in `6.5.1-ghatak.5` on 1 Jan 2027, 20:54 IST):**
  Toolbox hub with **SQL Injection (`sqlmap`)**, **Content Discovery (`ffuf`)**,
  **Web Server Scan (`nikto`)**, **Tech Fingerprint (`whatweb`)** and **WordPress Scan (`wpscan`)**.
  All five run inside the existing Debian chroot / rootless VM, installed on demand (apt, GitHub
  arm64 release, RubyGems); no root or extra hardware needed. See `docs/release-notes-6.5.1-ghatak.5.md`.
- **Phase 2 — Recon, capture, cracking & forensics (planned):** subdomain/OSINT recon, packet
  capture and analysis, password/hash cracking tools beyond the existing Hashcat flow, and basic
  mobile/forensics helpers — subject to device/rootless feasibility checks.
- **Phase 3 — Advanced network attacks (planned):** additional network attack tooling that needs
  monitor-mode adapters or root; only where the hardware and legal constraints are clear.

> User direction: these are **hands-on tool modules** like the existing app modules (real engines,
> real screens, help, findings, export), not generic app-idea list items.

---

## Already in upstream (not a gap — do NOT rebuild)

Verified by reading the code. StrykerOSS 6.5.1 already has:

- **Dashboard engine card** (`vm_card`): VM start/stop, boot status badge, specs, CPU/RAM stats
  graphs, USB passthrough list.
- **Rootless gating in the drawer**: `ROOT` badges on root-only modules (HID Attacks, USB Arsenal,
  MAC changer), rows locked until the VM is ready, rootless section note, toast explaining why.
- **First-run capability probe** (`DeviceCapabilities`): arch, root, memory, storage, network,
  UML/QEMU probe, recommended engine plan; engine status pill in the drawer (`EngineStatus`).
- **Wordlist manager**: catalog, downloader, generator, normalizer, preview, picker.
- **Nmap**: target history (last used targets), profiles, save output, share output, report.
- **Nuclei**: findings UI, per-site reports/logs, install flow.
- **Other modules**: handshakes (capture/crack/export), Hashcrack dialog, Metasploit, Hydra,
  SearchSploit, Arsenal, GeoMac, VNC, cameradar, WhisperPair, rootless QEMU/UML engine, core
  manager, logs, OTA self-update (verified downloads), About/credits, settings (Wi-Fi, local
  network, privacy, VM).
- **App shortcut** for opening the terminal (res/xml/shortcuts.xml).
- English + Chinese strings.

So "capability badges / engine card" is **already there** — skip it.

---

## Confirmed gaps worth building (our additions)

Searched the codebase: no `engagement`/`workspace` module, no `pdf`/`markdown` report export,
no favourites, no real scan-history/diff, no theme picker, no non-EN/ZH localisation, no DIY
shortcuts beyond terminal.

| # | Idea | Size | Rootless? | Notes |
| --- | --- | --- | --- | --- |
| 1 | **Own brand identity**: app icon/adaptive icon + `Links.java` + About screen + palette refresh | S–M | ✅ | High visibility. Upstream icon, Telegram/site links and credits are still shown. Replace icon, point GitHub/issues at our repo, add "Upstream: StrykerOSS by zalexdev" credit block, keep GPL notices. |
| 2 | **Indian-language localisation** (Malayalam `values-ml/`, Hindi `values-hi/`) | M | ✅ | Only EN/ZH exist. Start with navigation, dashboard, onboarding, settings labels, dialogs. Untranslated keys fall back to English automatically. |
| 3 | **Scan history + diff** | M–L | ✅ | Persist Nmap/Nuclei runs (SQLite/JSON), browse past scans, compare two runs to show new/gone/changed hosts & findings. Nmap's existing "history" only remembers recent target strings. |
| 4 | **Engagement workspace + report export** | L | ✅ | Project container tying hosts, findings, handshakes, payloads, notes; one-click Markdown/HTML report (print to PDF via WebView), zip of evidence. |
| 5 | **Saved scan presets** (Nmap/Nuclei/Hydra/MSF argument profiles) + one-tap run | M | ✅ | Nmap has profiles already; check how far they go before building. |
| 6 | **Quick actions / custom app shortcuts** | S | ✅ | Add more launcher shortcuts (e.g. Local network scan, Web scanner) beside the terminal one; Android 7.1+ `ShortcutManager` dynamic shortcuts for favourite modules. |
| 7 | **Backup & restore** | M | ✅ | Export/import settings, saved networks, custom arsenal entries, wordlists list as a zip with checksum. |
| 8 | **Theme / accent picker** | S–M | ✅ | Choose accent colour / AMOLED dark / follow system, stored in prefs, applied via `Theme` overlay. |
| 9 | **In-app "What's new / Fork info"** | S | ✅ | Show fork version, CHANGELOG and upstream credit in About or a dialog; makes the fork's changes visible to users. |
| 10 | **Scheduled scans** | M | ✅ | WorkManager runs a chosen preset on Wi-Fi/charging and posts a notification summary. |
| 11 | **Arsenal packs** | M | ✅ | Import/download bundles of custom arsenal entries with checksums + author metadata. |
| 12 | **Terminal comfort** | M | ✅ | Font size, colour schemes, saved command snippets. |
| 13 | **Activity timeline** | M | ✅ | Unified feed: scan finished / handshake captured / crack done / update installed. |
| 14 | **In-app FAQ / docs** | S–M | ✅ | "Works rootless vs needs root" table, USB adapter setup guides, troubleshooting. |

## Recommended sequence

1. **v6.5.1-ghatak.1** — release the current fork build (CI, APK, mirrored runtime assets).
2. **v6.5.2-ghatak.2 — "Identity"**: own app icon + About/credits/links + palette refresh
   (#1, #9) — makes GhatakOSS visibly ours.
3. **v6.5.3-ghatak.3 — "Malayalam"**: start `values-ml` (+ `values-hi`) translation of the
   main screens (#2) — great for sharing with friends in Kerala.
4. **v6.6-ghatak.4 — "History"**: scan history + diff (#3), then quick actions/presets (#5, #6).
5. **v6.7-ghatak.5 — "Reports"**: engagement workspace + report export (#4).

Keep each new module self-contained under `com.sharat.ghatakoss.<module>` and reuse
`Core.java` helpers. Test every change on a non-rooted arm64 phone (rootless VM mode) and, where
possible, on a rooted one.
