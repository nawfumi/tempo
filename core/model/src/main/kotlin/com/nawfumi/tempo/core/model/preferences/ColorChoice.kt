package com.nawfumi.tempo.core.model.preferences

/**
 * Optional palette override.
 *
 * [DEFAULT] keeps the value coming from the active theme preset (or the
 * semantic default for a task priority).
 */
enum class ColorChoice {
    DEFAULT,
    GREEN,
    BLUE,
    PURPLE,
    ORANGE,
    RED,
    TEAL,
    PINK,
}
