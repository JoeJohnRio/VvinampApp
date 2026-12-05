package com.example.vvinamp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeSettingsTest {

    private val appSettings = FakeAppSettings()

    @Test
    fun `starts green when nothing is saved`() {
        assertEquals(AppColorTheme.Green, ThemeSettings(appSettings).theme.value)
    }

    @Test
    fun `falls back to green when the saved theme no longer exists`() {
        appSettings.putString("color_theme", "Pink")

        assertEquals(AppColorTheme.Green, ThemeSettings(appSettings).theme.value)
    }

    @Test
    fun `every theme comes back after a restart`() {
        AppColorTheme.entries.forEach { theme ->
            ThemeSettings(appSettings).select(theme)

            assertEquals(theme, ThemeSettings(appSettings).theme.value)
        }
    }

    @Test
    fun `text and icons read as well in every theme as in green`() {
        val green = contrasts(AppColorTheme.Green.colorScheme)

        AppColorTheme.entries.forEach { theme ->
            contrasts(theme.colorScheme).forEach { (pair, ratio) ->
                // 4.5 is the WCAG AA minimum; a few green pairs are already under it, and no theme may go lower.
                val minimum = minOf(4.5f, green.getValue(pair))
                assertTrue(ratio >= minimum, "${theme.name}: $pair is $ratio, needs $minimum")
            }
        }
    }

    @Test
    fun `a skin's song display and playing tile are readable`() {
        AppColorTheme.entries.filter { it.isSkin }.forEach { theme ->
            val scheme = theme.colorScheme
            val ratios = mapOf(
                "display text" to contrast(theme.skin!!.displayText, scheme.surfaceContainerLowest),
                "artist on the display" to contrast(scheme.inversePrimary, scheme.surfaceContainerLowest),
                "playing tile" to contrast(scheme.onTertiaryContainer, scheme.tertiaryContainer),
            )
            ratios.forEach { (pair, ratio) -> assertTrue(ratio >= 4.5f, "${theme.name}: $pair is $ratio") }
        }
    }

    private fun contrasts(scheme: ColorScheme): Map<String, Float> {
        val surfaces = mapOf(
            "background" to scheme.background,
            "surface" to scheme.surface,
            "surfaceContainerLow" to scheme.surfaceContainerLow,
            "surfaceContainer" to scheme.surfaceContainer,
            "surfaceContainerHigh" to scheme.surfaceContainerHigh,
            "surfaceDim" to scheme.surfaceDim,
        )
        val texts = mapOf(
            "inversePrimary" to scheme.inversePrimary,
            "surfaceBright" to scheme.surfaceBright,
            "outline" to scheme.outline,
            "onSurfaceVariant" to scheme.onSurfaceVariant,
            "primary" to scheme.primary,
            "error" to scheme.error,
        )
        return buildMap {
            surfaces.forEach { (surfaceName, surface) ->
                texts.forEach { (textName, text) -> put("$textName on $surfaceName", contrast(text, surface)) }
            }
            put("onPrimary on primary", contrast(scheme.onPrimary, scheme.primary))
            put("inversePrimary on onPrimary", contrast(scheme.inversePrimary, scheme.onPrimary))
            put("inversePrimary on secondary", contrast(scheme.inversePrimary, scheme.secondary))
            put("inversePrimary on surfaceVariant", contrast(scheme.inversePrimary, scheme.surfaceVariant))
            put("onBackground on secondary", contrast(scheme.onBackground, scheme.secondary))
            put("surfaceDim on onBackground", contrast(scheme.surfaceDim, scheme.onBackground))
            put("error on errorContainer", contrast(scheme.error, scheme.errorContainer))
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
