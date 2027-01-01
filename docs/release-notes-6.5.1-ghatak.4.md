GhatakOSS **6.5.1-ghatak.4** — Soft UI (Concept G), 24 themes, Neon emblem, credits & UI design archive

Based on StrykerOSS 6.5.1 by [zalexdev](https://github.com/zalexdev/strykerapp) (GPL-3.0); new work below is GhatakOSS fork-specific and by **Sharat S Unnithan**.

## Concept G — Soft UI / Claymorphism
- Selected Material 3 design direction implemented in the app: puffy rounded clay cards (24–28dp radii), tonal surfaces, soft contrast and a floating clay feel across the dashboard, settings, About and all rebuilt Material components.
- New **Settings → Appearance & Soft UI themes** screen with 24 live palette cards (light + dark preview on every card).
- Palette changes apply instantly (activity recreate) and recolor Material 3 roles: primary, primary container, secondary, tertiary, surfaces/containers, outlines, text, switches, buttons, dialogs and bottom sheets.

## 24 built-in palettes
Mint Clay (default) · Peach Clay · Lavender Cloud · Sky Putty · Rose Quartz · Butter Cream · Sage Garden · Coral Reef · Ocean Foam · Lilac Mist · Apricot Sand · Matcha Latte · Blueberry Milk · Strawberry Mochi · Pistachio · Cotton Candy · Terracotta · Glacier · Honeycomb · Orchid · Sea Salt · Ember · Graphite · Midnight Neon

Every palette follows the device light/dark mode with its own light and dark tonal roles.

## Neon GhatakOSS Cyber Emblem
- The new neon **GhatakOSS by Sharat S Unnithan** emblem is now the app icon (adaptive + round + legacy densities), Play icon, About hero, Welcome slide, drawer header and main toolbar brand mark.

## Creator credits
- About screen now has a **Creator & maintainer** section with Sharat S Unnithan's GitHub, LinkedIn, YouTube and Instagram links.
- README, NOTICE, CHANGELOG and this release credit the creator; upstream StrykerOSS attribution and GPL-3.0 are preserved.

## UI design archive
- New [`ui-designs/`](https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/tree/main/ui-designs) folder with all 10 Material 3 concepts (A–J): browsable `index.html` gallery, each concept HTML + full-resolution PNG (light & dark), shared CSS/JS and a README explaining every direction.

## Under the hood
- `GhatakThemeManager` applies the saved Soft UI palette before `super.onCreate()` in every activity, including floating-dialog and immersive themes.
- Layout/resource conversion: accent, surface and container colors now resolve through Material 3 theme attributes so palettes reach the whole UI.

## Release
- Built, signed, released and published on **1 January 2027** by the GitHub Actions workflow `release-scheduled.yml`. GitHub's scheduler dropped the `30 6 1 1 *` cron trigger, so the workflow was started manually with `workflow_dispatch` (run `53152668800` on `e9d3069`) after two publisher fixes (`7c4674d`, `e9d3069`). OTA clients pick it up through `ghatak_manifest.json` (legacy `stryker_manifest.json` kept byte-identical) within 15 minutes.
