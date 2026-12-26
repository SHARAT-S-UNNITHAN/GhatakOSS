# GhatakOSS — UI Design Concepts (Material 3)

All ten Material 3 directions explored for GhatakOSS live in this folder so anyone can open them,
compare them and see exactly what was discussed. Every concept is a **self-contained HTML page**
(with `shared.css` / `shared.js` for F–J) plus a full-resolution PNG screenshot showing **Light and
Dark** side by side.

> **Open [`index.html`](index.html) in a browser** for the clickable gallery (same as
> [`gallery.html`](gallery.html)).

## Selected direction: Concept G — Soft UI / Claymorphism

**Concept G was chosen and implemented in GhatakOSS `6.5.1-ghatak.4`.**

| | |
| --- | --- |
| **Style** | Soft UI / Claymorphism — puffy pastel clay surfaces, inflated round quick-action buttons, squishy toggle, soft clay shadows and a floating clay pill navigation bar |
| **Preview** | [`concept-g.png`](concept-g.png) · [`selected-concept-g.png`](selected-concept-g.png) · [`concept-g.html`](concept-g.html) |
| **In the app** | Material 3 tonal surfaces + 24 clay palettes (`Settings → Appearance & Soft UI themes`), clay card radii (24–28dp), pill buttons, tonal switches, Neon GhatakOSS Cyber Emblem branding |
| **Default palette** | **Mint Clay** (`#2F7D6B` on `#F1F8F5` light · `#7FDBC5` on `#0C1512` dark) |
| **Engine** | `app/src/main/java/com/sharat/ghatakoss/ui/GhatakThemeManager.java` · `AppearanceFragment.java` |
| **Theme resources** | `res/values/themes_palettes.xml`, `res/values/colors_palettes.xml`, `res/values-night/colors_palettes.xml` |

### 24 built-in palettes (light + dark tonal roles each)

| # | Palette | # | Palette | # | Palette | # | Palette |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 01 | **Mint Clay** (default) | 07 | Sage Garden | 13 | Blueberry Milk | 19 | Honeycomb |
| 02 | Peach Clay | 08 | Coral Reef | 14 | Strawberry Mochi | 20 | Orchid |
| 03 | Lavender Cloud | 09 | Ocean Foam | 15 | Pistachio | 21 | Sea Salt |
| 04 | Sky Putty | 10 | Lilac Mist | 16 | Cotton Candy | 22 | Ember |
| 05 | Rose Quartz | 11 | Apricot Sand | 17 | Terracotta | 23 | Graphite |
| 06 | Butter Cream | 12 | Matcha Latte | 18 | Glacier | 24 | Midnight Neon |

Each palette defines Material 3 roles: `primary`, `onPrimary`, `primaryContainer`,
`onPrimaryContainer`, `secondary*`, `tertiary*`, `background`, `surface`,
`surfaceContainerLowest/Low/High/Highest`, `surfaceVariant`, `onSurface`, `onSurfaceVariant`,
`outline`, `outlineVariant`, inverse roles and `ripple`. Light values live in `values/`, dark
values in `values-night/`, and every palette follows the device light/dark mode automatically.

## All ten concepts

### Part 1 — Material 3 baselines

| | Concept | Files | Key traits |
| --- | --- | --- | --- |
| **A** | Command Center | [`concept-a.html`](concept-a.html) · [`concept-a.png`](concept-a.png) | Bento metric tiles, conic status ring, primary + tonal actions, auto-update switch card |
| **B** | Tool Shelf | [`concept-b.html`](concept-b.html) · [`concept-b.png`](concept-b.png) | Search-first tool list, featured primary card, category chips, READY/IDLE/SCAN pills |
| **C** | Focus Workspace | [`concept-c.html`](concept-c.html) · [`concept-c.png`](concept-c.png) | Segmented control, calm hierarchy, hero engine stats, tonal quick actions, outlined release card |
| **D** | Operations Feed | [`concept-d.html`](concept-d.html) · [`concept-d.png`](concept-d.png) | Update banner, app-launcher shortcuts, engine-health meters, recent-activity timeline |
| **E** | Console Ops | [`concept-e.html`](concept-e.html) · [`concept-e.png`](concept-e.png) | Monospace hints, command bar, live terminal output card, engine-mode chips |

### Part 2 — Style explorations

| | Concept | Files | Key traits |
| --- | --- | --- | --- |
| **F** | Bento Grid | [`concept-f.html`](concept-f.html) · [`concept-f.png`](concept-f.png) | M3 Expressive mixed-size bento tiles, hero block, big numbers, green/blue/ink color blocks, 28–32px radii |
| **G** | **Soft UI / Claymorphism** ★ | [`concept-g.html`](concept-g.html) · [`concept-g.png`](concept-g.png) | Pastel puffy surfaces, soft dual light/dark shadows, round inflated buttons, clay toggle, floating pill nav — **selected & implemented** |
| **H** | Glassmorphism · Aurora | [`concept-h.html`](concept-h.html) · [`concept-h.png`](concept-h.png) | Frosted translucent glass cards over an emerald/teal aurora, luminous orb, glass bottom bar |
| **I** | Bold Blocks · Neo-Brutalist | [`concept-i.html`](concept-i.html) · [`concept-i.png`](concept-i.png) | Thick ink outlines, hard offset shadows, sticker badges, ticker strip, loud green/blue/coral blocks |
| **J** | Editorial Swiss | [`concept-j.html`](concept-j.html) · [`concept-j.png`](concept-j.png) | Paper-like surfaces, oversized “System ready.” headline, hairline rules, numbered tool index, release strip |

## Brand icon

The **Neon GhatakOSS Cyber Emblem by Sharat S Unnithan** (hooded figure, neon green `G` frame,
crown, `>_` terminal prompt and India map) is used as the app icon (adaptive, round and legacy
densities), Play icon, About hero, Welcome slide, drawer header and main toolbar mark.

![GhatakOSS Neon Cyber Emblem](../images/neon_ghatak_emblem.png)

## Credits

- **Design directions, Concept G selection, palette system, Neon emblem and implementation:**
  [Sharat S Unnithan](https://github.com/SHARAT-S-UNNITHAN) —
  [LinkedIn](https://www.linkedin.com/in/sharat-s-unnithan-b363852a7) ·
  [YouTube](https://www.youtube.com/@gamersharat) ·
  [Instagram](https://www.instagram.com/gamer_sharat_/)
- **Upstream:** GhatakOSS is a GPL-3.0 fork of [StrykerOSS](https://github.com/zalexdev/strykerapp)
  by [zalexdev](https://github.com/zalexdev). Concepts A–J use GhatakOSS branding only; upstream
  credit is preserved in [`NOTICE.md`](../NOTICE.md) and the in-app About screen.
- **License:** GNU GPL v3.0 (see [`LICENSE`](../LICENSE)).
