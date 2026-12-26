# Design system

The design system lives in `:core:designsystem`. It is the only place where
colors, typography, shapes, spacing and reusable visual components are defined.

## Direction

A modern, minimal, productivity-focused interface: clean surfaces, soft neutral
backgrounds, restrained cards, clear typography hierarchy and meaningful
iconography. Avoid a heavy dashboard feel.

## Theme entry point

```kotlin
@Composable
fun TempoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    preset: TempoThemePreset = TempoThemePreset.TEMPO,
    accentColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityHighColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityMediumColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    priorityLowColor: TempoPaletteColor = TempoPaletteColor.DEFAULT,
    content: @Composable () -> Unit,
)
```

- Light and dark schemes are complete and follow Material 3 roles.
- Dynamic color is **off by default** so semantic priority colors and the brand
  palette stay consistent. It can be enabled per-call when a user preference
  exists.
- When dynamic color is active on Android 12+, it replaces the preset and accent
  color scheme; Settings states this explicitly and disables those controls.
- `TempoThemePreset` provides built-in palettes (`TEMPO`, `OCEAN`, `FOREST`,
  `SUNSET`, `VIOLET`); `TempoPaletteColor` overrides the accent or task priority
  colors, with `DEFAULT` preserving the preset/semantic color.
- The app passes the persisted user choices from `MainActivity`; features only
  read `MaterialTheme.colorScheme` and `MaterialTheme.tempoColors`.
- Use `MaterialTheme.colorScheme` for UI roles and `MaterialTheme.tempoColors`
  for semantic colors.

## Files

```
core/designsystem/src/main/kotlin/com/nawfumi/tempo/core/designsystem/
├── theme/
│   ├── Color.kt          raw palette values (internal)
│   ├── ColorScheme.kt    light/dark schemes + semantic colors
│   ├── Type.kt           typography scale
│   ├── Shape.kt          corner radii
│   ├── Spacing.kt        4dp spacing tokens
│   ├── ThemePresets.kt   preset palettes, accent and priority overrides
│   └── TempoTheme.kt     theme composable
└── component/
    ├── TempoButton.kt
    ├── TempoCard.kt
    ├── TempoDialog.kt
    ├── TempoLoadingIndicator.kt
    ├── TempoEmptyState.kt
    ├── TempoErrorState.kt
    ├── TempoSectionHeader.kt
    └── ComponentPreviews.kt
```

## Color

### Material roles

Light theme primary is a deep teal (`#00696B`); dark theme primary is a soft
teal (`#80D5D6`). Neutral surfaces are warm, low-contrast and lightly tinted.

All standard roles are defined for both schemes: primary, secondary, tertiary,
error, background, surface, surface variants, outline, inverse and surface tint.

### Semantic colors

Access with `MaterialTheme.tempoColors`:

| Token | Meaning | Light | Dark |
| --- | --- | --- | --- |
| `priorityHigh` | High priority | `#2E7D32` | `#9CD69F` |
| `priorityMedium` | Medium priority | `#9A5B00` | `#FFB95C` |
| `priorityLow` | Low priority | `#0061A4` | `#8FCDFF` |
| `overdue` | Overdue task | `#B3261E` | `#FFB4AB` |
| `completed` | Completed task | `#2E7D32` | `#9CD69F` |
| `habitCompleted` | Habit ✓ | `#2E7D32` | `#9CD69F` |
| `habitMissed` | Habit ✗ | `#B3261E` | `#FFB4AB` |
| `currentHour` | Current schedule hour | `#CCE8E7` | `#324B4B` |

**Never rely on color alone.** Pair semantic colors with text or an icon
(for example "High" plus a filled indicator, or ✓ / ✗ for habits).

### Rules

- Feature modules must not hardcode `Color(...)` values.
- New semantic colors are added to `TempoExtendedColors` with light and dark
  variants, not used ad hoc.
- Check contrast against the surface they appear on in both themes.

## Typography

Platform default font family (system font scaling and locale coverage).

| Style | Size / line height | Weight |
| --- | --- | --- |
| `displaySmall` | 36 / 44 | SemiBold |
| `headlineMedium` | 28 / 36 | SemiBold |
| `headlineSmall` | 24 / 32 | SemiBold |
| `titleLarge` | 22 / 28 | SemiBold |
| `titleMedium` | 16 / 24 | SemiBold |
| `titleSmall` | 14 / 20 | Medium |
| `bodyLarge` | 16 / 24 | Normal |
| `bodyMedium` | 14 / 20 | Normal |
| `bodySmall` | 12 / 16 | Normal |
| `labelLarge` | 14 / 20 | Medium |
| `labelMedium` | 12 / 16 | Medium |
| `labelSmall` | 11 / 16 | Medium |

Use `MaterialTheme.typography.*`; do not create one-off `TextStyle`s in
features. Numeric values that should not shift width use the
`TextStyle.tabularNumerals()` helper (`fontFeatureSettings = "tnum"`). Format
displayed digits with the locale-aware helpers in `DateTimeFormat.kt` rather
than calling `toString()` on numbers.

## Shapes

| Token | Radius |
| --- | --- |
| `extraSmall` | 4dp |
| `small` | 8dp |
| `medium` | 12dp |
| `large` | 16dp |
| `extraLarge` | 24dp |

Use `MaterialTheme.shapes.*`.

## Spacing

4dp grid from `TempoSpacing`:

| Token | Value |
| --- | --- |
| `none` | 0dp |
| `xxs` | 2dp |
| `xs` | 4dp |
| `sm` | 8dp |
| `md` | 12dp |
| `lg` | 16dp |
| `xl` | 24dp |
| `xxl` | 32dp |
| `xxxl` | 48dp |
| `screenHorizontal` | 16dp |
| `screenVertical` | 16dp |

Prefer tokens over literal dp values.

## Components

| Component | Purpose | Notes |
| --- | --- | --- |
| `TempoButton` | Primary, tonal or text action | `variant`, optional leading icon, disabled state |
| `TempoCard` | Group related content | Tonal surface, no shadow, optional click |
| `TempoDialog` | Confirm destructive/irreversible actions | Optional dismiss label |
| `TempoLoadingIndicator` | Full-screen loading | Optional message; only when there is no content yet |
| `TempoEmptyState` | Screen with no data | Icon, title, message, optional action |
| `TempoErrorState` | Actionable error | Title, message, optional retry |
| `TempoSectionHeader` | Section title | Optional subtitle and trailing slot |

### Usage

```kotlin
TempoEmptyState(
    icon = Icons.Filled.Home,
    title = stringResource(R.string.home_empty_title),
    message = stringResource(R.string.home_empty_message),
)
```

```kotlin
TempoButton(
    text = stringResource(R.string.save),
    onClick = viewModel::save,
    variant = TempoButtonVariant.Primary,
)
```

## Accessibility

- Touch targets at least 48dp; habit cells in Phase 4 must be comfortably
  tappable and custom compact icon buttons must declare a 48dp minimum.
- Keep numeric text readable with system font scaling; prefer wrapping or
  ellipsis over shrinking text below readable sizes.
- Text supports system font scaling; avoid fixed-height text containers.
- Provide content descriptions for meaningful icons. Decorative icons use
  `contentDescription = null` when adjacent text carries the meaning.
- Do not encode state using only color; add text, icons or shapes.
- Maintain readable contrast in light and dark themes.
- Charts (Phase 6) need accessible descriptions and text summaries.
- Test with large font sizes and narrow screens.

## Previews

Use `@ThemePreviews` from `:core:ui` for light/dark previews and
`@DevicePreviews` for phone/tablet checks. The design system itself uses plain
`@Preview` annotations to avoid a dependency on `:core:ui`.

Every new screen and reusable component should have at least one preview.

## Extending the system

1. Add a token (color/typography/spacing) to the theme, not to a feature.
2. Add a component only if it is reused by at least two features or is a
   fundamental visual primitive.
3. Keep components stateless and driven by parameters; no business logic.
4. Add a preview and document the component in this file.
