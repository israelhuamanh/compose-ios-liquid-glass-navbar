# Thick-Stroke Icon Style Guide (`ICON_STYLE_GUIDE.md`)

All navigation and action icons in [`AppIcons.kt`](../src/com/yourapp/ui/icons/AppIcons.kt) follow a unified, hand-crafted stroke family inspired by **BitChord / Telegram** icons.

---

## Visual Rules

| Property | Value | Notes |
| :--- | :--- | :--- |
| **Canvas / Viewport** | `24.dp` × `24.dp`, `24f` × `24f` | Standard Compose `ImageVector` grid |
| **Stroke Weight** | `2.2f` (`STROKE = 2.2f`) | Bold enough to read crisply over refracted Liquid Glass |
| **Stroke Cap** | `StrokeCap.Round` | Softens every open line end |
| **Stroke Join** | `StrokeJoin.Round` | Rounds corners instead of sharp miters |
| **Fill / Tint** | `stroke = SolidColor(Color.Black)`, no fill | Tint is applied dynamically by Material 3 `Icon(...)` |
| **Safe Padding** | ~`3f` – `21f` inside `24f` viewport | Prevents clipping when active tab icons scale to `1.08f` |

---

## Template for Adding New Icons

```kotlin
val Settings: ImageVector by lazy {
    ImageVector.Builder(
        name = "app_settings",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = stroke,
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            // Draw paths using curveTo / arcToRelative / lineTo inside [3f..21f]
        }
    }.build()
}
```

### Tips for Keeping the Family Consistent
1. **Use `arcToRelative` for full circles** (as in `AppIcons.Search`) instead of polygons.
2. **Avoid heavy filled areas:** keep glyphs outline-based so `unselectedTint` (`0.65f` alpha) and `selectedTint` (`1f` alpha + `1.08f` scale) clearly distinguish active vs. inactive tabs without needing separate `Filled` and `Outlined` icon sets.
3. **Preview at `24.dp` and `28.dp`** on both light (`#000000` on frosted white) and dark (`#FFFFFF` on frosted dark) backgrounds.
