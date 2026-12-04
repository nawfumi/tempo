package com.nawfumi.tempo.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Brand palette
//
// Raw color values are private to the design system. Feature code must always
// consume colors through `MaterialTheme.colorScheme` or
// `MaterialTheme.tempoColors` so that themes stay consistent and testable.
// ---------------------------------------------------------------------------

internal val Primary40 = Color(0xFF00696B)
internal val OnPrimary40 = Color(0xFFFFFFFF)
internal val PrimaryContainer40 = Color(0xFF9CF1F2)
internal val OnPrimaryContainer40 = Color(0xFF002020)

internal val Secondary40 = Color(0xFF4A6363)
internal val OnSecondary40 = Color(0xFFFFFFFF)
internal val SecondaryContainer40 = Color(0xFFCCE8E7)
internal val OnSecondaryContainer40 = Color(0xFF051F1F)

internal val Tertiary40 = Color(0xFF4B607C)
internal val OnTertiary40 = Color(0xFFFFFFFF)
internal val TertiaryContainer40 = Color(0xFFD3E4FF)
internal val OnTertiaryContainer40 = Color(0xFF041C35)

internal val Error40 = Color(0xFFBA1A1A)
internal val OnError40 = Color(0xFFFFFFFF)
internal val ErrorContainer40 = Color(0xFFFFDAD6)
internal val OnErrorContainer40 = Color(0xFF410002)

internal val Background40 = Color(0xFFFAFDFB)
internal val OnBackground40 = Color(0xFF191C1C)
internal val Surface40 = Color(0xFFFAFDFB)
internal val OnSurface40 = Color(0xFF191C1C)
internal val SurfaceVariant40 = Color(0xFFDAE5E4)
internal val OnSurfaceVariant40 = Color(0xFF3F4948)
internal val Outline40 = Color(0xFF6F7979)
internal val OutlineVariant40 = Color(0xFFBEC9C8)
internal val InverseSurface40 = Color(0xFF2D3131)
internal val InverseOnSurface40 = Color(0xFFEFF1F0)
internal val InversePrimary40 = Color(0xFF80D5D6)

internal val Primary80 = Color(0xFF80D5D6)
internal val OnPrimary80 = Color(0xFF003738)
internal val PrimaryContainer80 = Color(0xFF004F50)
internal val OnPrimaryContainer80 = Color(0xFF9CF1F2)

internal val Secondary80 = Color(0xFFB0CCCB)
internal val OnSecondary80 = Color(0xFF1B3534)
internal val SecondaryContainer80 = Color(0xFF324B4B)
internal val OnSecondaryContainer80 = Color(0xFFCCE8E7)

internal val Tertiary80 = Color(0xFFB3C8E8)
internal val OnTertiary80 = Color(0xFF1C314B)
internal val TertiaryContainer80 = Color(0xFF334863)
internal val OnTertiaryContainer80 = Color(0xFFD3E4FF)

internal val Error80 = Color(0xFFFFB4AB)
internal val OnError80 = Color(0xFF690005)
internal val ErrorContainer80 = Color(0xFF93000A)
internal val OnErrorContainer80 = Color(0xFFFFDAD6)

internal val Background80 = Color(0xFF191C1C)
internal val OnBackground80 = Color(0xFFE0E3E2)
internal val Surface80 = Color(0xFF191C1C)
internal val OnSurface80 = Color(0xFFE0E3E2)
internal val SurfaceVariant80 = Color(0xFF3F4948)
internal val OnSurfaceVariant80 = Color(0xFFBEC9C8)
internal val Outline80 = Color(0xFF899392)
internal val OutlineVariant80 = Color(0xFF3F4948)
internal val InverseSurface80 = Color(0xFFE0E3E2)
internal val InverseOnSurface80 = Color(0xFF2D3131)
internal val InversePrimary80 = Color(0xFF00696B)

// ---------------------------------------------------------------------------
// Semantic palette
//
// These colors carry meaning (priority, overdue, completion, ...) and are not
// part of the Material 3 color scheme. They are exposed through
// `MaterialTheme.tempoColors`. Meaning must never be conveyed by color alone;
// pair these colors with text or icons.
// ---------------------------------------------------------------------------

internal val PriorityHighLight = Color(0xFF2E7D32)
internal val PriorityHighDark = Color(0xFF9CD69F)

internal val PriorityMediumLight = Color(0xFF9A5B00)
internal val PriorityMediumDark = Color(0xFFFFB95C)

internal val PriorityLowLight = Color(0xFF0061A4)
internal val PriorityLowDark = Color(0xFF8FCDFF)

internal val OverdueLight = Color(0xFFB3261E)
internal val OverdueDark = Color(0xFFFFB4AB)

internal val CompletedLight = Color(0xFF2E7D32)
internal val CompletedDark = Color(0xFF9CD69F)

internal val HabitCompletedLight = Color(0xFF2E7D32)
internal val HabitCompletedDark = Color(0xFF9CD69F)

internal val HabitMissedLight = Color(0xFFB3261E)
internal val HabitMissedDark = Color(0xFFFFB4AB)

internal val CurrentHourLight = Color(0xFFCCE8E7)
internal val CurrentHourDark = Color(0xFF324B4B)
