# GhatakOSS Toolbox — Phase 1 screenshot gallery

These images are **UI design mockups** rendered from the actual layouts, colours and strings of
the new Toolbox screens (`6.5.1-ghatak.5`). They are **not device screenshots** — GhatakOSS is
built and released in GitHub Actions, so no physical phone or emulator is attached to the build.

| # | Screen | Image |
| --- | --- | --- |
| 1 | Toolbox hub — hero card, five web tools, how-it-works card | ![Toolbox hub](01_toolbox_hub.png) |
| 2 | SQL Injection (sqlmap) — installed, scan running, injection findings | ![SQL Injection](02_sql_injection.png) |
| 3 | Content Discovery (ffuf) — wordlist picker, hits with HTTP status | ![Content Discovery](03_content_discovery.png) |
| 4 | Web Server Scan (Nikto) — TLS target, tuning codes, findings | ![Web Server Scan](04_web_server_scan.png) |
| 5 | Tech Fingerprint (WhatWeb) — technology fingerprint result | ![Tech Fingerprint](05_tech_fingerprint.png) |
| 6 | WordPress Scan (WPScan) — version, user and plugin findings | ![WordPress Scan](06_wordpress_scan.png) |
| 7 | First-time install — ffuf installing inside the Debian chroot | ![ffuf installation](07_ffuf_installation.png) |

## What to look for

- **Toolbox hub** — one drawer entry, five tool cards, each with icon, tagline, category chip and
  installed / install-needed status, plus a three-step "How it works" card.
- **Tool screen** — inline help at the top, install card that turns green when the binary exists in
  the guest, a CONFIGURE form generated from `ToolCatalog`, Run / Stop buttons, LIVE OUTPUT,
  parsed FINDINGS with severity dots and the Export / share report button.
- **Install flow** — apt / GitHub / RubyGems output streams into the install log with no black box.

The source tool definitions live in
[`ToolCatalog.java`](../app/src/main/java/com/sharat/ghatakoss/toolbox/ToolCatalog.java).

*Authorised testing only. GhatakOSS is a GPL-3.0 fork of StrykerOSS by zalexdev.*
