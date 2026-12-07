# Integration Guide (`INTEGRATION_GUIDE.md`)

Follow these 5 steps to install the iOS-style Floating & Liquid Glass Navigation Bar in any Jetpack Compose project.

---

## Step 1: Copy the Source Package

Copy `src/com/yourapp/ui/` into your Android module (`app/src/main/java/<your_package>/ui/`):

- `ui/components/FloatingBottomBar.kt` — default pill navbar (zero GPU overhead)
- `ui/components/GlassNavBar.kt` — iOS 26 Liquid Glass navbar with scroll collapse
- `ui/components/LiquidGlass.kt` — `Modifier.liquidGlass`, `isGlassSupported()`, `LocalLiquidGlassEnabled`, `LocalAppBackdrop`
- `ui/components/BottomFadeScrim.kt` — 16-stop bottom gradient + `floatingNavBarBottomClearance()`
- `ui/components/floatingtabbar/` — `FloatingTabBar.kt` & `GlassSelectionPill.kt`
- `ui/components/backdrop/` — `Kyant0/backdrop` AGSL & `RenderEffect` source engine
- `ui/icons/AppIcons.kt` — thick-stroke round-capped vector icons

Then find-and-replace the package prefix:
- `com.yourapp.ui` → `com.yourcompany.yourapp.ui`

---

## Step 2: Provide `LocalAppBackdrop` & `LocalLiquidGlassEnabled`

In your root Scaffold (`examples/MainScaffoldExample.kt`), create an **opaque** `LayerBackdrop` so the glass blurs the actual page background rather than transparent pixels:

```kotlin
val useGlass = liquidGlassEnabled && isGlassSupported()
val windowBackground = MaterialTheme.colorScheme.surfaceContainerLowest
val paintBackdrop: ContentDrawScope.() -> Unit = remember(windowBackground) {
    {
        drawRect(windowBackground)
        drawContent()
    }
}
val appBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
val glassScrollConnection = rememberFloatingTabBarScrollConnection()

CompositionLocalProvider(
    LocalLiquidGlassEnabled provides liquidGlassEnabled,
    LocalAppBackdrop provides appBackdrop,
) {
    // ...
}
```

---

## Step 3: Record the Content Layer Only When Liquid Glass Is Active

Inside your `Scaffold` body, attach `Modifier.layerBackdrop(appBackdrop)` and `Modifier.nestedScroll(glassScrollConnection)` **conditionally**:

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .then(if (useGlass) Modifier.layerBackdrop(appBackdrop) else Modifier)
        .then(if (useGlass && isOnMainTabs) Modifier.nestedScroll(glassScrollConnection) else Modifier)
) {
    // Your NavHost / tab screens go here
}
```

> **Why conditional?** When `liquidGlassEnabled` is `false` (default), your app skips offscreen backdrop layer recording completely—guaranteeing 60/120 fps on budget devices.

---

## Step 4: Layer `BottomFadeScrim` + the Navbar

Place `BottomFadeScrim` behind the navbar (`zIndex(5f)` vs `zIndex(6f)`):

```kotlin
if (isOnMainTabs) {
    BottomFadeScrim(
        pageColor = windowBackground,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .zIndex(5f)
    )

    if (useGlass) {
        GlassNavBar(
            tabs = bottomTabs,
            selectedIndex = selectedTabIndex,
            onTabSelected = onSelectIndex,
            scrollConnection = glassScrollConnection,
            onActiveTabTap = onActiveTabTap,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(6f)
        )
    } else {
        FloatingBottomBar(
            tabs = bottomTabs,
            selectedIndex = selectedTabIndex,
            onTabSelected = onSelectIndex,
            onActiveTabTap = onActiveTabTap,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(6f)
        )
    }
}
```

> **Note about `GlassNavBar`'s last tab:** By design (`mergeStandaloneWhenExpanded = true`), the **last tab** in `tabs` (e.g., **Search**) lives inside the pill when expanded and pops out as a standalone circle beside the active tab circle when collapsed during scroll.

---

## Step 5: Add Bottom Clearance to Every Scrollable Screen

In every `LazyColumn`, `LazyVerticalGrid`, or scrollable container shown behind the floating bar, apply `floatingNavBarBottomClearance()`:

```kotlin
LazyColumn(
    state = listState,
    contentPadding = PaddingValues(
        top = 12.dp,
        bottom = floatingNavBarBottomClearance()
    )
) {
    // items...
}
```

If you also show a Snackbar or contextual floating action bar on main tab screens, add `bottom = floatingNavBarBottomClearance()` or `padding(bottom = 92.dp)` so it sits cleanly above the dock.

---

## Reusable Prompt / Context for AI Assistants

If you want an AI coding assistant to install this kit in a future project, paste this prompt along with the repository URL:

> *"Install the floating & opt-in Liquid Glass navigation bar from `https://github.com/israelhuamanh/compose-ios-liquid-glass-navbar` following `docs/SPEC.md`, `docs/DEPENDENCIES.md`, and `docs/INTEGRATION_GUIDE.md`. Keep `liquidGlassEnabled = false` by default, add the Liquid Glass toggle in Settings/Personalization using `examples/LiquidGlassSettingsToggle.kt`, add `BottomFadeScrim` and `floatingNavBarBottomClearance()` to all main scrollable tabs, and generate matching `2.2px` round-capped icons following `docs/ICON_STYLE_GUIDE.md`."*
