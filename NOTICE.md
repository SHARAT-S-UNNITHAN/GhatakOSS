# NOTICE — Fork attribution

**GhatakOSS** is a modified fork of **StrykerOSS**.

- **Original work**: StrykerOSS — <https://github.com/zalexdev/strykerapp>
  Copyright (C) 2021-2026 zalexdev
  Licensed under the GNU General Public License v3.0 (see [`LICENSE`](LICENSE)).
- **Fork**: GhatakOSS — <https://github.com/SHARAT-S-UNNITHAN/GhatakOSS>
  Copyright (C) 2026 GhatakOSS contributors
  Licensed under the GNU General Public License v3.0.

## What changed in this fork

Included as of the initial rebrand scaffold (2026-12-23), relative to upstream commit `7590566`:

- Renamed the Android package / `applicationId` / namespace from `com.zalexdev.stryker` to
  `com.sharat.ghatakoss` (Java/Kotlin sources, resources, manifest, Gradle files, ProGuard rules,
  JNI symbol, and the shell assets that embed the app data path).
- Changed the Gradle root project name and the app display name to **GhatakOSS**.
- Rewrote `README.md` for the fork and added `NOTICE.md` and `docs/FORK_PLAN.md`.

Upstream code, the GPL-3.0 `LICENSE`, and `THIRD-PARTY-NOTICES.md` are kept as-is. Runtime data
paths (`/data/local/stryker`, `/sdcard/Stryker`) and the upstream OTA / chroot download endpoints
are still shared with upstream at this stage; they will be changed as described in
[`docs/FORK_PLAN.md`](docs/FORK_PLAN.md).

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
