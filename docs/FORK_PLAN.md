# GhatakOSS — Fork Plan & Architecture

_Last updated: 2027-01-01_

GhatakOSS is a rebranded, independently maintained fork of
[StrykerOSS](https://github.com/zalexdev/strykerapp) (GPL-3.0).

- **Fork base**: upstream `main` @ `7590566` (95 commits of history preserved)
- **Fork package**: `com.sharat.ghatakoss` (was `com.zalexdev.stryker`)
- **Display name**: GhatakOSS
- **Our repo**: `https://github.com/SHARAT-S-UNNITHAN/GhatakOSS` (public)
- **Upstream remote**: `upstream` → `https://github.com/zalexdev/strykerapp.git`

---

## 1. What the app is (architecture at a glance)

A single-Activity Android app (Java, minSdk 24, targetSdk/compileSdk 37, arm64-v8a only) that
drives a Debian trixie arm64 environment on a rooted device.

| Layer | Where | Notes |
| --- | --- | --- |
| UI host | `app/src/main/java/com/sharat/ghatakoss/MainActivity.java` | Drawer navigation, fragment per module |
| Feature modules | `.../ghatakoss/{about,account,appintro,arsenal,cameradar,coremanger,custom,dashboard,engine,exploithub,geomac,handshakes,hashcrack,hid,hydra,install,license,localnetwork,logger,macchanger,metasploit,netdetect,nmap,nuclei,ota,searchsploit,settings,usbarsenal,utils,vnc,wifi,wordlists,wpair}` | Each is self-contained |
| Core helpers | `.../utils/Core.java` | Preferences, SQLite, asset extraction, `generateSuProcess()`, chroot mount/repair |
| Installer / onboarding | `.../appintro/slides/Slide3.java`, `.../install/InstallService.java` | Root check → download chroot → extract to `/data/local/stryker` → mount |
| OTA / downloads | `.../ota/StrykerEndpoints.java`, `UpdateManager.java`, `ManifestService.java` | ⚠️ still points at upstream GitHub |
| Native code | `app/src/main/jni/` (ndk-build) | JNI symbol renamed to `Java_com_sharat_ghatakoss_...` |
| Shell assets | `app/src/main/assets/{stryker,stryker-ch,bootroot_env,android-su}` | App-data paths updated to `com.sharat.ghatakoss` |
| Embedded terminal | `terminal/` (`com.stryker.terminal`), `NeoTermBridge/`, `NeoLang/`, `chrome-tabs/`, `Xorg/` | Git subprojects; own namespaces unchanged |
| Rootless mode | `app/src/main/assets/rootless/` + `.../engine/` | QEMU VM boot of the same rootfs |
| Runtime data | `/data/local/stryker/release` (chroot), `/sdcard/Stryker/` (shared user data) | Keep names for upstream rootfs compatibility |

### Build setup

- Gradle 8.13 wrapper, AGP 8.13.2, Kotlin 1.8.22, JDK 17
- `compileSdk 37`, `ndkVersion 25.1.8937393`, `externalNativeBuild.ndkBuild` (`Android.mk`)
- Release: R8 minify + shrinkResources; signing properties `STRYKER_RELEASE_STORE_*` (kept from
  upstream on purpose)
- CI: `.github/workflows/android.yml` (ubuntu-latest, JDK 17, `./gradlew build`)
- **Local machine status**: `C:\Android` has platforms 33 & 36, build-tools 33/35, cmdline-tools;
  **missing** platform 37, the NDK, and a JDK 17 (only Java 24 installed). Until those are
  installed, use GitHub Actions to build. See §5.

---

## 2. Done — rebrand scaffold (this commit)

- [x] Full-history clone of upstream; `origin` renamed to `upstream`
- [x] Package rename `com.zalexdev.stryker` → `com.sharat.ghatakoss` across 355 files:
  Java/Kotlin sources, resources & layouts, AndroidManifest, Gradle files, ProGuard rules,
  shell assets, JNI symbol (`neigh.c`), directories moved under `com/sharat/ghatakoss`
- [x] `applicationId` / `namespace` → `com.sharat.ghatakoss`
- [x] `settings.gradle` rootProject → `GhatakOSS`
- [x] Display strings: `app_name`, About/welcome/terminal launcher labels and in-app brand
  mentions → GhatakOSS (default + `values-zh`)
- [x] `README.md` rewritten for the fork; `NOTICE.md` added (attribution + GPL obligations)
- [x] `docs/FORK_PLAN.md` (this file), `CHANGELOG.md`, `docs/CONTRIBUTIONS.md`,
  `docs/FEATURE_IDEAS.md`
- [x] Public repo pushed to `github.com/SHARAT-S-UNNITHAN/GhatakOSS`; CI build passes and uploads
  the APK artifact
- [x] Version bumped to `6.5.1-ghatak.1` (`versionCode 6511`)
- [x] OTA manifest / runtime download endpoints repointed to our own repo (`StrykerEndpoints.java`,
  `stryker_manifest.json`) and runtime assets mirrored into our own releases (`chroot-650`,
  `rootless-650`, `rootless-main`) with identical SHA-256 checksums

### Deliberately NOT changed yet

| Item | Why | When |
| --- | --- | --- |
| `/data/local/stryker/release` | Upstream rootfs tarball and scripts hard-code it | After we mirror/rebuild the rootfs (§7.3) |
| `/sdcard/Stryker/*` | Shared data paths expected by chroot scripts & wordlists | Same as above |
| `STRYKER_RELEASE_*` signing prop names | Compatibility with documented CI/keystore flow | Optional later |
| `com.stryker.terminal` namespace and `@color/stryker_*` resource names | Internal identifiers, no user impact, rename is churn + risk | Optional cleanup |
| Hard-coded brand text in layouts (`account_fragment.xml`, `activity_geomac_inline.xml`, …) | Part of the UI restyle pass | Phase 2 |
| About-screen social links (`t.me/strykerapp`, `stryker.zalexdev.com`, upstream GitHub) | Must stay as attribution for upstream, but should be relabeled as *Upstream links* | Phase 2 |

---

## 3. Phase 1 — Make the fork stand on its own

1. **Push to GitHub & get a green CI build**
   - Create a public repo `GhatakOSS` (no README/license template), then:
     ```powershell
     git -C C:\Users\shara\GhatakOSS remote add origin https://github.com/<user>/GhatakOSS.git
     git -C C:\Users\shara\GhatakOSS push -u origin main
     ```
   - Watch `.github/workflows/android.yml`. It installs platform 33 / build-tools 34 while
     `compileSdk` is 37 — if AGP does not auto-fetch platform 37 on the runner, update the
     `sdkmanager` line to include `platforms;android-37` and matching build-tools.
   - Download the `app-debug.apk` artifact from the Actions run.
2. **Mirror runtime assets into our own GitHub Release** (so the fork does not depend on
   upstream's release bucket and stays within GitHub's 2 GB/file limit):
   - `chroot-main/chroot64-debian.tar.gz` (~237 MB) — used by rootful install
   - `chroot-650/chroot64-debian.tar.gz` (~297 MB) — current `debian_v2` (v650+)
   - `rootless-main/*` (`qemu-system-aarch64`, `Image`, `libslirp.so`, `initrd.img`, `rootfs.imgz`)
   - Copy checksums; **do not change sha256/size values** if bytes are identical.
   - Repoint `StrykerEndpoints.java` (`GITHUB_REPO`, `MANIFEST_URL`, fallback URLs) and the URLs
     inside our copy of `stryker_manifest.json` to our repo / release tag.
   - Keep `FALLBACK_*` pointing to our release even if the manifest fetch fails.
   - GPL note: redistributing the rootfs is fine (GPL-compatible components), but keep
     `THIRD-PARTY-NOTICES.md` and offer the rootfs source / recipes (`images/rootfs/build.sh`).
3. **Own app icon & launcher identity**
   - Replace `mipmap*/appicon*`, `mipmap*/ic_launcher*`, adaptive icon XML, splash/onboarding
     art. Keep an original icon (do not reuse upstream artwork).
4. **Fresh-install check on a rooted arm64 device/emulator**
   - First launch → install flow extracts chroot into `/data/local/stryker/release`, mounts it,
     terminal opens in the chroot.
   - Verify dashboard, local network scan, terminal, core manager, `chmod`/`dos2unix` of
     `/data/data/com.sharat.ghatakoss/files`.
   - ⚠️ Both apps share `/data/local/stryker`; installing GhatakOSS alongside original StrykerOSS
     can conflict. Uninstall the original first (or use a clean device).
   - ⚠️ Changing the package means existing StrykerOSS data under
     `/data/data/com.zalexdev.stryker` is not migrated; users start fresh.

---

## 4. Phase 2 — UI restyle (our look, not upstream's)

1. **Theme tokens**: `res/values/colors.xml`, `themes.xml`, `values-night/` — introduce a new
   palette (keep `@color/stryker_*` names as aliases initially so no mass layout edits are needed,
   then rename references if desired).
2. **Dashboard & drawer**: `Dashboard`, `MainActivity` drawer header, quick-action cards, hero
   background (`dash_hero_bg.xml`, `capability_scan_ring.xml`).
3. **Onboarding / installer slides**: `appintro/slides/*` — replace upstream copy & art.
4. **Hard-coded brand text in layouts** (grep `Stryker` in `res/layout` & `res/values*`):
   `account_fragment.xml`, `activity_geomac_inline.xml`, `HideActivity`, etc. → GhatakOSS.
5. **About screen**: `AboutFragment` + `about_*` strings — our title/footer, relabel upstream
   GitHub/Telegram/site as *Upstream links*, keep GPL license screen intact.
6. **Terminal launcher**: `terminal_launcher_label`, `shortcut_terminal_long`, launcher icon.
7. **Motion/typography polish**: fonts in `res/font`, Lottie animations under `res/raw`.

---

## 5. Local build environment (if you want to build on this PC)

Currently installed: Java 24, Gradle wrapper 8.13, `C:\Android` with platforms 33 & 36,
build-tools 33/35, platform-tools, cmdline-tools.

Install the missing pieces (admin shell):

```powershell
# 1) JDK 17 (Temurin) — required by AGP/Gradle 8.13
winget install --id EclipseAdoptium.Temurin.17.JDK
# set JAVA_HOME to the new JDK 17 before running gradlew

# 2) SDK components via sdkmanager (path may be cmdline-tools\latest\bin)
& C:\Android\cmdline-tools\latest\bin\sdkmanager.bat `
    "platforms;android-37" "build-tools;37.0.0" "ndk;25.1.8937393" "cmake;3.22.1"

# 3) Build
cd C:\Users\shara\GhatakOSS
.\gradlew.bat assembleDebug
```

If `android-37` / `build-tools;37.0.0` are not available in your SDK channel yet, rely on the
GitHub Actions build (which auto-downloads via AGP) or pin `compileSdk` to an installed platform
only as a last resort (upstream tracks 37, so prefer CI first).

Estimated local download: NDK ~600 MB + platform/build-tools ~150 MB.

---

## 6. Phase 3 — Feature backlog (pick & prioritize)

Inherited upstream modules already cover: WiFi scan/deauth/WPS, handshake capture + Hashcat
cracking, BLE WhisperPair, Nmap, Nuclei, Metasploit, Hydra, SearchSploit, Arsenal hub, HID /
DuckyScript, USB Arsenal, MAC changer, GeoMac, VNC desktop, cameradar, wordlists, rootless QEMU.

Candidate fork features (nothing here is implemented yet):

- **Engagement / session workspace** — name a project, attach hosts/findings/handshakes/payloads
  to it, export a single client-ready report (Markdown/HTML/PDF) from the device.
- **Scan history & diffing** — persist Nmap/Nuclei runs and show new/changed findings between
  scans.
- **Saved presets & templates** — reusable scan profiles, Nmap/Nuclei argument presets, arsenal
  snippets.
- **Custom themes & accent color picker**, compact dashboard widgets, fully reworked onboarding.
- **Self-update from our repo** — point OTA at our own `ghatakoss_manifest.json` and releases.
- **Wordlist manager** — in-app download/update (rockyou, seclists subsets) with checksums.
- **Home-screen quick actions / shortcuts** (scan LAN, open terminal, start web scan).
- **Multi-language strings** — complete non-English translations.

Suggested first fork feature: **Scan history + engagement workspace** (high visible value, no
new root tooling needed).

---

## 7. Runtime path & endpoint migration reference

### 7.1 Paths

| Path | Current | Plan |
| --- | --- | --- |
| App-private files | `/data/data/com.sharat.ghatakoss/files/...` | ✅ updated everywhere (Core, assets, JNI, rootless, Magisk policy lookup) |
| Chroot root | `/data/local/stryker/release` | keep; rename only together with rootfs rebuild + `Core.CHROOT_ROOT` + installer + scripts + strings |
| Shared storage | `/sdcard/Stryker/{exploits,captured,wordlists,payloads,...}` | keep for rootfs script compatibility |
| Terminal module | `com.stryker.terminal` (JNI `Java_com_stryker_terminal_...`) | unchanged |

### 7.2 Endpoints (DONE — now pointing at GhatakOSS)

| File | Constant | Now points to |
| --- | --- | --- |
| `ota/StrykerEndpoints.java` | `GITHUB_REPO` | `https://github.com/SHARAT-S-UNNITHAN/GhatakOSS` |
| same | `MANIFEST_URL` | `https://raw.githubusercontent.com/SHARAT-S-UNNITHAN/GhatakOSS/main/stryker_manifest.json` |
| same | `FALLBACK_CHROOT_64` | our `chroot-650/chroot64-debian.tar.gz` |
| same | `FALLBACK_ROOTLESS_QEMU`, `_LIBSLIRP` | our `rootless-main/...` |
| same | `FALLBACK_ROOTLESS_KERNEL`, `_INITRD`, `_ROOTFS` | our `rootless-650/...` |
| `stryker_manifest.json` | `debian_v2`, `rootless_v2` | our release URLs, same sha256/size |
| `stryker_manifest.json` | `app` (self-update) | our APK release (update on every release) |

Legacy manifest keys (`core/chroot64`, `core/chroot32`, `core/debian`, `rootless`) are only read
by old upstream app versions; our v6.5.1 build reads `debian_v2` / `rootless_v2`, so those legacy
URLs can stay on upstream.

### 7.3 If we rename `/data/local/stryker` later

Touch points: `utils/Core.java` (`CHROOT_ROOT`, folder checks), `appintro/slides/Slide2.java` &
`Slide3.java`, `settings/SettingsHomeFragment.java`, `res/values*/strings.xml`
(`settings_delete_step_wipe`), `images/rootfs/build.sh` (and rebuilt rootfs), any scripts under
`app/src/main/assets` that reference `/data/local/stryker` (grep first), and migration code for
existing installs. Not worth doing until we host our own rootfs.

---

## 8. Publishing checklist (GitHub, public repo)

- [ ] Create repo `GhatakOSS` on GitHub (public, no template)
- [ ] `git remote add origin https://github.com/<user>/GhatakOSS.git && git push -u origin main`
      (use a PAT with `repo` scope, or install GitHub CLI `gh` and `gh auth login`)
- [ ] Confirm CI green and download APK artifact
- [ ] Verify `LICENSE`, `NOTICE.md`, `THIRD-PARTY-NOTICES.md`, and upstream link are visible
- [ ] Create Release (tag `v6.5.1-ghatak.1`) with signed (or clearly labeled unsigned) debug/release
      APK and a short changelog crediting upstream
- [ ] For every distributed APK: link the matching source tag/commit (GPL-3.0 §6)
- [ ] Add `FORK_PLAN.md` progress updates to release notes

---

## 9. Risks & caveats

- **Device-only verification**: most modules need root + external USB WiFi adapter (monitor mode)
  or gadget-capable kernel; there is no meaningful emulator test for those.
- **Huge downloads**: chroot tarballs are 237–297 MB; mirroring needs release assets under GitHub's
  2 GB per-file limit and available bandwidth.
- **Upstream drift**: periodically `git fetch upstream && git merge upstream/main` (expect conflicts
  in renamed files/strings; resolve with `git`, keep `com.sharat.ghatakoss`).
- **Legal / safety**: keep the authorized-testing-only disclaimer; do not ship changes that target
  people without consent. GPL-3.0 requires source availability for binaries you distribute.
- **Security**: the app runs as root and downloads code/assets over the network — keep the SHA-256
  verification paths in the downloader intact when repointing endpoints.

---

## 6. Toolbox — Phase 1 (web app testing), implemented and released 2027-01-01 in `6.5.1-ghatak.5` (20:54 IST)

New package `com.sharat.ghatakoss.toolbox` adds a drawer **Toolbox** entry and five Kali web tools
installed on demand inside the Debian chroot / rootless VM (apt / GitHub arm64 release / RubyGems):

| File | Role |
| --- | --- |
| `ToolCatalog.java` | Declarative catalog: ids, names, taglines, descriptions, inline help, install commands, accent colours, typed fields (text, wordlist, spinner, toggle) with defaults |
| `ToolEngine.java` | Builds the exact CLI command (`shellQuote`), runs it via `AdvancedProcess(..., true)`, strips ANSI, streams lines, parses per-tool findings, writes timestamped text transcript |
| `ToolInstaller.java` | Probes all tool binaries in the guest (`customChrootCommand`), installs one tool and re-checks `Core.hasBinary` |
| `ToolboxFragment.java` | Dependency-free hub: inflates `item_tool_card` per tool, shows installed/install-needed status, opens the tool screen in the fragment back stack |
| `CliToolFragment.java` | Generic runner: help card, install card + log, generated CONFIGURE form (remembered in `ghatak_toolbox_inputs` prefs), Run/Stop, live output, findings card, Export / share report via FileProvider |

Tools and install paths:

| Tool | Binary | Install source |
| --- | --- | --- |
| SQL Injection | `sqlmap` | Debian apt (`sqlmap`) |
| Content Discovery | `ffuf` | Debian apt (`ffuf`), automatic fallback to latest GitHub arm64 release tarball |
| Web Server Scan | `nikto` | Debian apt (`nikto`) |
| Tech Fingerprint | `whatweb` | Debian apt (`whatweb`) |
| WordPress Scan | `wpscan` | apt Ruby toolchain + `gem install wpscan` |

Screens are theme-aware Material 3 (all 24 palettes + dark mode), layouts:
`fragment_toolbox.xml`, `fragment_cli_tool.xml`, `item_tool_card.xml`, `item_finding.xml`,
`item_tool_field_text.xml`, `item_tool_field_spinner.xml`, `item_tool_field_switch.xml`,
`item_spinner_text.xml`. UI mockups + gallery: `docs/screenshots/`.

**Phases 2 (recon/capture/cracking/forensics) and 3 (advanced network attacks)** remain planned —
see `docs/FEATURE_IDEAS.md`.
