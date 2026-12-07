# Third-Party Notices & Attributions

This repository combines original integration code with vendored open-source components so the navigation bar compiles cleanly against modern Jetpack Compose versions without binary AAR mismatches.

## 1. `Kyant0/backdrop` (v2.0.0)
- **Location:** `src/com/yourapp/ui/components/backdrop/`
- **Upstream:** <https://github.com/Kyant0/backdrop>
- **Copyright:** Copyright 2025 Kyant0
- **License:** Apache License 2.0
- **Notes:** Vendored as source with KMP `expect`/`actual` declarations merged into Android and an added `backdropScale` parameter for lower-resolution effect rendering.

## 2. `compose-floating-tab-bar` (v1.0.1)
- **Location:** `src/com/yourapp/ui/components/floatingtabbar/FloatingTabBar.kt`
- **Upstream:** <https://github.com/elyesmansour/compose-floating-tab-bar>
- **Author:** Elyes Mansour
- **License:** Apache License 2.0
- **Notes:** Vendored as source for binary compatibility with newer Compose `SharedTransitionScope`; extended with centered iOS 26 cluster geometry, `mergeStandaloneWhenExpanded`, per-surface `tabBarContentModifier` factories, and horizontal drag-scrub support.

## 3. `liquid_glass_easy` (v4.3.4 — Physics Constants & Lens Motion)
- **Location:** `src/com/yourapp/ui/components/floatingtabbar/GlassSelectionPill.kt`
- **Upstream:** <https://pub.dev/packages/liquid_glass_easy>
- **Copyright:** Copyright (c) 2025 Ahmed Gamil
- **License:** MIT License
- **Notes:** Ported travel spring, held lift, acceleration squash/stretch, and glass-to-flat handover motion constants.

## 4. `Echo-Music` & `BitChord`
- **Upstream:**
  - <https://github.com/EchoMusicApp/Echo-Music> (GPL-3.0)
  - <https://github.com/kushagrasinghx/BitChord> (GPL-3.0)
- **License:** GNU General Public License v3.0 (GPL-3.0)
- **Notes:** Inspired the dual-mode navigation bar architecture (`FloatingBottomBar` default + opt-in `GlassNavBar`), `BottomFadeScrim` 16-stop cubic gradient, `LiquidGlass.kt` configuration constants, and `2.2px` round-capped thick-stroke icon style (`AppIcons`).
