# Design & Technical Specification (`SPEC.md`)

This document defines the **architecture, visual design pillars, motion physics, shaders, layout metrics, and performance rules** required to reproduce this navigation bar identically in any Jetpack Compose Android application.

---

## 1. Design Pillars

The navigation bar sits at the intersection of three design systems:

1. **iOS 26 Floating & Liquid Glass Aesthetic:**
   - Pill-shaped floating dock centered above the system gesture/navigation bar (`NAV_BAR_GUTTER = 19.dp`, `NAV_BAR_LIFT = 6.dp`, `GESTURE_BAR_FLOOR = 15.dp`).
   - Dual presentation:
     - **Default mode (`FloatingBottomBar`):** Solid/translucent floating pill with zero backdrop capture or GPU shader cost.
     - **Opt-in Liquid Glass mode (`GlassNavBar`):** Real-time backdrop sampling, vibrancy, Gaussian blur, AGSL refraction lens, specular rim highlight, and scroll-driven inline collapse.
2. **Material 3 Expressive & Editorial Clarity:**
   - Uses `MaterialTheme.colorScheme` tokens (`surfaceContainerHigh`, `surfaceContainerLowest`, `primary`, `onSurfaceVariant`, `outlineVariant`) in default mode so it adapts automatically to dynamic color, light theme, and dark theme.
   - Editorial readability above all: `BottomFadeScrim` prevents abrupt text clipping behind the floating dock, and `floatingNavBarBottomClearance()` guarantees the last item of every scrollable screen clears the bar completely.
3. **Tactile Motion & Haptics:**
   - Under-damped springs, directional stretch/squash along travel velocity, finger-tracked horizontal drag scrubbing across tabs, and subtle haptic ticks (`ContextClick` on selection, `SegmentTick` on drag boundary crossing).

---

## 2. Dual-Mode Architecture (Performance-First)

Real-time backdrop capture (`graphicsLayer` recording of the entire screen) + Gaussian blur + AGSL lens refraction can stutter on entry-level GPUs. Therefore, **Liquid Glass is OFF by default** and gated cleanly:

| State | Rendered Bar | Backdrop Layer Recording | Nested Scroll | Target Hardware |
| :--- | :--- | :--- | :--- | :--- |
| `liquidGlassEnabled = false` **(Default)** | `FloatingBottomBar` | **Disabled** (zero overhead) | Not attached | All devices (API 24+) |
| `liquidGlassEnabled = true` on **API 31–32** | `GlassNavBar` (blur + tint + rim) | Enabled (`Modifier.layerBackdrop`) | Attached | Android 12+ (`RenderEffect`) |
| `liquidGlassEnabled = true` on **API 33+** | `GlassNavBar` (full AGSL lens + chromatic aberration) | Enabled (`Modifier.layerBackdrop`) | Attached | Android 13+ (`RuntimeShader`) |
| `liquidGlassEnabled = true` on **API < 31** | Falls back automatically to `FloatingBottomBar` | **Disabled** | Not attached | Android 7–11 |

Capability check:
```kotlin
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S
```

---

## 3. Layout & Dimension Constants

Both `FloatingBottomBar` and expanded `GlassNavBar` share identical outer dimensions so toggling Liquid Glass changes the **material**, not the **layout**:

| Constant | Value | Purpose |
| :--- | :--- | :--- |
| `NAV_BAR_GUTTER` | `19.dp` | Horizontal margin from screen edges |
| `NAV_BAR_LIFT` | `6.dp` | Vertical gap above `floatingBarInsets` |
| `GESTURE_BAR_FLOOR` | `15.dp` | Minimum bottom inset even if gesture hint is hidden (`WindowInsets.navigationBars.union(WindowInsets(bottom = 15.dp))`) |
| `PILL_INSET` | `4.dp` | Inner padding between outer pill edge and tab items |
| `TAB_VERTICAL_PADDING` | `6.5.dp` | Vertical padding inside each tab |
| `TAB_ICON_SIZE` | `24.dp` | Icon box size (`TAB_ICON_LABEL_GAP = 1.dp`) |
| `tabLabelStyle()` | `10.sp`, `letterSpacing = 0.4.sp` | Compact 1-line tab label |
| `FLOATING_NAV_BAR_HEIGHT` | `64.dp` | Approximate bar height used to compute bottom clearance |
| `FLOATING_NAV_BAR_EXTRA_CLEARANCE` | `20.dp` | Breathing room above the bar at scroll end |

### Inline Collapse Metrics (`GlassNavBar`)
When scrolling down on a screen wired with `Modifier.nestedScroll(glassScrollConnection)`:
- `FloatingTabBar` transitions from `ExpandedBar` (all tabs in one unified pill) to `InlineBar` (active tab circle + standalone last tab circle, e.g., **Search**).
- `INLINE_GUTTER = 28.dp`, `INLINE_SPACING = 14.dp`, `INLINE_LIFT = 7.dp`.
- Scrolling back up or tapping the collapsed active circle re-expands the bar.

---

## 4. Motion & Physics Constants

### Default Bar (`FloatingBottomBar`)
- **Spring:** `GlassSpring = spring(dampingRatio = 0.72f, stiffness = 320f)` — settles with one gentle overshoot in ~330 ms.
- **Liquid Elongation:**
  - `lag = (abs(pillTargetPx - animatedPillOffset) / tabStepPx).coerceIn(0f, 1f)`
  - `scaleX = 1f + lag * 0.16f` (`STRETCH = 0.16f`)
  - `scaleY = 1f - lag * 0.16f * 0.5f` (`SQUASH = 0.5f`)
- **Tab Scale:** Active tab icon scales to `1.08f` on `GlassSpring`.
- **Drag Scrubbing:** `detectHorizontalDragGestures` tracks finger position across tabs, updates `dragOffset` live, fires `HapticFeedbackType.SegmentTick` on tab crossings, and commits selection on release.

### Liquid Glass Selection Pill (`GlassSelectionPill`)
Ported from `liquid_glass_easy` (`LiquidGlassLensMotion`):
- **3 coupled springs:**
  1. `position`: tab-step travel spring.
  2. `liftX` / `liftY`: under-damped inflation springs lifting the pill `+9.dp` (`PILL_GROW_HEIGHT`) taller than the bar on tap or drag.
  3. `glassPresence` / `material`: fast spring turning the selection pill into a refracting lens mid-flight and smoothly handing back to a flat fill (`isFlat = true`) after passing `HANDOVER_START`.
- **Acceleration squash:** Second derivative of position per frame stretches width during acceleration and compresses during braking.

---

## 5. Liquid Glass Shader Pipeline (`LiquidGlass.kt` + `backdrop/`)

Applied via `Modifier.liquidGlass(shape = RoundedCornerShape(percent = 50))`:

1. **Backdrop Resolution Scale (`GLASS_RESOLUTION_SCALE = 0.33f`):**
   Records and blurs the backdrop at 1/3 resolution (~9x fewer pixels) — the Gaussian blur hides any upsampling while keeping frame times smooth.
2. **Color Vibrancy:** `colorControls(saturation = 1f + 0.5f * VIBRANCY)` (`VIBRANCY = 1f` → `1.5f` saturation).
3. **Gaussian Blur:** `blur(8.dp * resolutionScale)` via `android.graphics.RenderEffect`.
4. **AGSL Lens Refraction (API 33+):**
   - `RoundedRectRefractionWithDispersionShaderString`
   - `refractionHeight = 24.dp * resolutionScale` (`0.5f * 48.dp`)
   - `refractionAmount = 24.dp * resolutionScale`
   - `depthEffect = true`
   - `chromaticAberration = true`
5. **Rim Highlight & Shadow:** `Highlight.Default` (directional specular edge) + `Shadow.Default` (elevations in `FloatingTabBar` are set to `0.dp` to avoid double-shadow offscreen passes).
6. **Adaptive Tint & Legibility:**
   - Surface tint: `Color(0xFFFAFAFA)` at `0.4f` alpha in light theme; `Color(0xFF121212)` at `0.4f` alpha in dark theme.
   - Foreground content (`glassContentColor()`): pure `Color.Black` in light theme, pure `Color.White` in dark theme (unselected at `0.65f` alpha), guaranteeing contrast over arbitrary refracted content.
   - Selected indicator (`glassIndicatorColor()`): `Color.White.copy(alpha = 0.5f)` in light theme, `Color.White.copy(alpha = 0.14f)` in dark theme.
7. **Opaque Backdrop Requirement:**
   `rememberLayerBackdrop` **must** paint the window/page background first (`drawRect(windowBackground); drawContent()`). If the recorded layer is transparent, the blur samples nothing and underlying text shows through sharp.

---

## 6. Bottom Fade Scrim & Content Clearance (`BottomFadeScrim.kt`)

- **Why 16 color stops (`STOPS = 16`) with `EaseInCubic`?**
  A 2-stop linear gradient across `148.dp` produces visible banding on 8-bit displays. Sampling `EaseInCubic.transform(t)` across 16 stops keeps the top edge imperceptible and avoids any per-frame GPU blur cost.
- **Z-order layering inside root `Box`:**
  1. `zIndex(0f)`: Main `NavHost` / scrollable content (wrapped in `layerBackdrop(appBackdrop)` only when `useGlass == true`).
  2. `zIndex(5f)`: `BottomFadeScrim(pageColor = windowBackground)`.
  3. `zIndex(6f)`: `GlassNavBar` or `FloatingBottomBar`.
  4. `zIndex(8f)`+: Optional contextual overlays / snackbars positioned above `floatingNavBarBottomClearance()`.
- **Scrollable list padding rule:**
  Every scrollable list on a root tab **must** pass:
  ```kotlin
  contentPadding = PaddingValues(bottom = floatingNavBarBottomClearance())
  ```
  so the final item scrolls cleanly above the floating dock.
