# Dependencies & Compatibility (`DEPENDENCIES.md`)

This kit is **zero-AAR-bloat**: all `backdrop` and `floatingtabbar` code is included directly as Kotlin source files, so it only depends on standard **Jetpack Compose** and **Kotlin Coroutines**.

---

## 1. Android SDK & Build Toolchain

| Requirement | Recommended / Tested | Minimum Supported |
| :--- | :--- | :--- |
| **Kotlin** | `2.2.10` (or `2.0+`) | `2.0.0` |
| **Android Gradle Plugin (AGP)** | `8.7+` / `9.3.3` | `8.2+` |
| **JDK** | `17` or `21` | `17` |
| **`compileSdk`** | `35` – `37` | `34` |
| **`minSdk`** | `24` (Android 7.0) | `24` (use `FloatingBottomBar` below API 31; Liquid Glass activates automatically on API 31+) |

> **Why `compileSdk >= 34`?**
> `android.graphics.RenderEffect` (API 31) and `android.graphics.RuntimeShader` / AGSL (API 33) are referenced directly in `backdrop/` behind `Build.VERSION.SDK_INT` checks.

---

## 2. Gradle Dependencies (`gradle/libs.versions.toml` + `app/build.gradle.kts`)

### Required for the Navbar & Liquid Glass Engine

```toml
[versions]
composeBom = "2026.09.00" # Minimum recommended: 2024.10.00+ (Compose UI 1.7+ for GraphicsLayer & SharedTransitionLayout)
activityCompose = "1.13.0"
coroutines = "1.10.2"

[libraries]
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-foundation = { group = "androidx.compose.foundation", name = "foundation" }
androidx-compose-animation = { group = "androidx.compose.animation", name = "animation" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
```

In `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.kotlinx.coroutines.android)
}
```

### Optional (Recommended for Persisting the Liquid Glass Setting)

```toml
[versions]
datastore = "1.3.0"
lifecycleRuntimeCompose = "2.11.0"

[libraries]
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
```

---

## 3. AndroidManifest & Edge-to-Edge Setup

The floating bar relies on `WindowInsets.navigationBars` (`floatingBarInsets`) and looks best with edge-to-edge enabled in your `MainActivity`:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
        // ...
    }
}
```

Make sure your root `Scaffold` uses `contentWindowInsets = WindowInsets(0, 0, 0, 0)` so child screens manage their own `statusBarsPadding()` while the floating bar sits cleanly over the bottom gesture area.

---

## 4. R8 / ProGuard Notes

- No reflection is used by `FloatingBottomBar`, `GlassNavBar`, `BottomFadeScrim`, `AppIcons`, or `backdrop/`.
- All AGSL shaders are compile-time string constants (`Shaders.kt`), so no extra `-keep` rules are needed for release builds (`isMinifyEnabled = true`).
