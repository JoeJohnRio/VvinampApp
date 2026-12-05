package com.example.vvinamp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject

// The layout is designed for phones: the web build centers the app in a column this wide, and bottom sheets match it.
val PhoneColumnMaxWidth = 480.dp

val vvinampDarkColorScheme = darkColorScheme(
    primary = AppColours.PrimaryGreen,
    onPrimary = AppColours.OnPrimaryBlack,
    outline = AppColours.Outline,
    inversePrimary = AppColours.OffWhite,

    background = AppColours.BackgroundBlack,
    onBackground = Color.White,

    surfaceBright = AppColours.SurfaceBrightBlack,
    onSurface = AppColours.Outline,
    surfaceContainerHighest = AppColours.SurfaceContainerHighestBlack,
    surfaceContainerHigh = AppColours.SurfaceContainerHighBlack,
    surfaceContainer = AppColours.SurfaceContainerBlack,
    surfaceVariant = AppColours.SurfaceVariant,
    secondary = AppColours.Secondary,
    surface = AppColours.SurfaceBlack,
    surfaceDim = AppColours.PitchBlack,
    surfaceContainerLow = AppColours.SurfaceContainerLow,

    error = AppColours.DestructiveRed,
    errorContainer = AppColours.errorContainer,
    onError = AppColours.onError,
    onErrorContainer = AppColours.onErrorContainer,
    onSecondary = Color.White
)

// The dark scheme moved to another hue. Each surface keeps its lightness, so text stays as readable as on the green theme.
private fun tintedScheme(hue: Float, accent: Color): ColorScheme {
    fun tint(grey: Color, saturation: Float = 0.3f, lighter: Float = 0f) =
        Color.hsl(hue, saturation, grey.red + lighter)

    val base = vvinampDarkColorScheme
    return base.copy(
        primary = accent,
        onPrimary = tint(base.onPrimary),
        surfaceTint = accent,
        background = tint(base.background),
        surface = tint(base.surface),
        surfaceContainerLow = tint(base.surfaceContainerLow),
        surfaceContainer = tint(base.surfaceContainer),
        surfaceContainerHigh = tint(base.surfaceContainerHigh),
        surfaceContainerHighest = tint(base.surfaceContainerHighest, saturation = 0.12f),
        surfaceVariant = tint(base.surfaceVariant),
        secondary = tint(base.secondary),
        // The pill behind the selected bottom tab.
        secondaryContainer = tint(base.secondary),
        surfaceBright = tint(base.surfaceBright, saturation = 0.12f),
        onSurfaceVariant = tint(base.surfaceBright, saturation = 0.12f, lighter = 0.1f),
        outline = tint(base.outline, saturation = 0.08f, lighter = 0.02f),
        onSurface = tint(base.onSurface, saturation = 0.08f, lighter = 0.02f),
    )
}

// The green theme turned into its negative: each grey is flipped, and the accent is green's opposite, darkened until it
// reads on the light surfaces. Photos and covers keep their colours.
private val invertedColorScheme = lightColorScheme(
    primary = AppColours.AccentMagenta,
    onPrimary = AppColours.OnPrimaryBlack.inverted(),
    surfaceTint = AppColours.AccentMagenta,
    inversePrimary = AppColours.OffWhite.inverted(),

    background = AppColours.BackgroundBlack.inverted(),
    onBackground = Color.Black,

    surface = AppColours.SurfaceBlack.inverted(),
    surfaceDim = AppColours.PitchBlack.inverted(),
    surfaceContainerLow = AppColours.SurfaceContainerLow.inverted(),
    surfaceContainer = AppColours.SurfaceContainerBlack.inverted(),
    surfaceContainerHigh = AppColours.SurfaceContainerHighBlack.inverted(),
    surfaceContainerHighest = AppColours.InvertedContainerHighest,
    surfaceVariant = AppColours.SurfaceVariant.inverted(),
    secondary = AppColours.Secondary.inverted(),
    onSecondary = Color.Black,
    secondaryContainer = AppColours.Secondary.inverted(),
    onSecondaryContainer = Color.Black,

    surfaceBright = AppColours.SurfaceBrightBlack.inverted(),
    onSurfaceVariant = AppColours.InvertedIcon,
    outline = AppColours.InvertedOutline,
    onSurface = AppColours.InvertedOutline,

    error = AppColours.InvertedError,
    errorContainer = AppColours.InvertedErrorContainer,
    onError = AppColours.onError,
    onErrorContainer = AppColours.onErrorContainer,
)

// A late-90s desktop music player. Its metal edges and level bars come from [Skin.Metal].
private val skin98ColorScheme = vvinampDarkColorScheme.copy(
    primary = AppColours.SkinDigits,
    onPrimary = AppColours.SkinMetalDark,
    surfaceTint = AppColours.SkinDigits,
    // The slider's thumb.
    tertiary = AppColours.SkinGold,
    // The playing song's tile.
    tertiaryContainer = AppColours.SkinPlaying,
    onTertiaryContainer = Color.White,
    inversePrimary = AppColours.SkinText,
    onBackground = AppColours.SkinText,
    background = AppColours.SkinMetal,
    surface = AppColours.SkinMetal,
    surfaceDim = AppColours.SkinMetalDark,
    surfaceContainerLow = AppColours.SkinMetalLow,
    surfaceContainer = AppColours.SkinMetalMid,
    surfaceContainerHigh = AppColours.SkinMetalHigh,
    // The song display.
    surfaceContainerLowest = AppColours.SkinDisplay,
    surfaceVariant = AppColours.SkinGroove,
    secondary = AppColours.SkinButton,
    secondaryContainer = AppColours.SkinButton,
    surfaceBright = AppColours.SkinTextSoft,
    onSurfaceVariant = AppColours.SkinTextSoft,
    outline = AppColours.SkinTextMuted,
    onSurface = AppColours.SkinTextMuted,
    error = AppColours.SkinError,
)

// A city at night. Its thin outlines, skyline and lit signs come from [Skin.Neon].
private val neonColorScheme = vvinampDarkColorScheme.copy(
    primary = AppColours.NeonPink,
    onPrimary = AppColours.NeonNight,
    surfaceTint = AppColours.NeonPink,
    tertiary = AppColours.NeonOrange,
    tertiaryContainer = AppColours.NeonCyan,
    onTertiaryContainer = AppColours.NeonNight,
    inversePrimary = AppColours.NeonText,
    onBackground = AppColours.NeonText,
    background = AppColours.NeonIndigo,
    surface = AppColours.NeonIndigo,
    surfaceDim = AppColours.NeonNight,
    surfaceContainerLow = AppColours.NeonIndigoLow,
    surfaceContainer = AppColours.NeonIndigoMid,
    surfaceContainerHigh = AppColours.NeonIndigoHigh,
    surfaceContainerLowest = AppColours.NeonDisplay,
    surfaceVariant = AppColours.NeonGroove,
    secondary = AppColours.NeonButton,
    secondaryContainer = AppColours.NeonButton,
    surfaceBright = AppColours.NeonTextSoft,
    onSurfaceVariant = AppColours.NeonTextSoft,
    outline = AppColours.NeonTextMuted,
    onSurface = AppColours.NeonTextMuted,
    error = AppColours.NeonError,
)

// An arcade machine's screen. Its thick blue lines and level blocks come from [Skin.Arcade].
private val arcadeColorScheme = vvinampDarkColorScheme.copy(
    primary = AppColours.ArcadeYellow,
    onPrimary = AppColours.ArcadeBlack,
    surfaceTint = AppColours.ArcadeYellow,
    tertiary = AppColours.ArcadeRed,
    tertiaryContainer = AppColours.ArcadeRedTile,
    onTertiaryContainer = Color.White,
    inversePrimary = Color.White,
    onBackground = Color.White,
    background = AppColours.ArcadeBlack,
    surface = AppColours.ArcadeBlack,
    surfaceDim = AppColours.ArcadeBlack,
    surfaceContainerLow = AppColours.ArcadeLow,
    surfaceContainer = AppColours.ArcadeMid,
    surfaceContainerHigh = AppColours.ArcadeHigh,
    surfaceContainerLowest = AppColours.ArcadeBlack,
    surfaceVariant = AppColours.ArcadeGroove,
    secondary = AppColours.ArcadeButton,
    secondaryContainer = AppColours.ArcadeButton,
    surfaceBright = AppColours.ArcadeTextSoft,
    onSurfaceVariant = AppColours.ArcadeTextSoft,
    outline = AppColours.ArcadeTextMuted,
    onSurface = AppColours.ArcadeTextMuted,
    error = AppColours.ArcadeError,
)

// A light desktop from the early 2000s: cream panels, a pale blue song display and glossy green buttons. Its shine and
// soft blue lines come from [Skin.Gloss].
private val skin01ColorScheme = vvinampDarkColorScheme.copy(
    primary = AppColours.GlossGreen,
    onPrimary = Color.White,
    surfaceTint = AppColours.GlossGreen,
    tertiary = AppColours.GlossBlue,
    tertiaryContainer = AppColours.GlossSelected,
    onTertiaryContainer = Color.White,
    inversePrimary = AppColours.GlossText,
    onBackground = Color.Black,
    background = AppColours.GlossCream,
    surface = AppColours.GlossCream,
    surfaceDim = AppColours.GlossBar,
    surfaceContainerLow = AppColours.GlossPanelLow,
    surfaceContainer = AppColours.GlossPanel,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = AppColours.GlossContainerHighest,
    surfaceContainerLowest = AppColours.GlossDisplay,
    surfaceVariant = AppColours.GlossGroove,
    secondary = AppColours.GlossButton,
    onSecondary = Color.Black,
    secondaryContainer = AppColours.GlossButtonDown,
    onSecondaryContainer = Color.Black,
    surfaceBright = AppColours.GlossTextSoft,
    onSurfaceVariant = AppColours.GlossTextSoft,
    outline = AppColours.GlossTextMuted,
    onSurface = AppColours.GlossTextMuted,
    error = AppColours.InvertedError,
    errorContainer = AppColours.InvertedErrorContainer,
)

private fun Color.inverted() = Color(1f - red, 1f - green, 1f - blue)

val ColorScheme.isLight: Boolean get() = background.luminance() > 0.5f

// The name is what gets saved, so renaming one resets it to Green for people who picked it.
// The pickers use this order: the default, then the themes that change the most.
enum class AppColorTheme(val colorScheme: ColorScheme, private val title: String? = null, val skin: Skin? = null) {
    Green(vvinampDarkColorScheme),
    Skin98(skin98ColorScheme, title = "Skin '98", skin = Skin.Metal),
    NeonCity(neonColorScheme, title = "Neon City", skin = Skin.Neon),
    Arcade(arcadeColorScheme, skin = Skin.Arcade),
    Skin01(skin01ColorScheme, title = "Skin '01", skin = Skin.Gloss),
    Inverted(invertedColorScheme),
    Blue(tintedScheme(hue = 215f, accent = AppColours.AccentBlue)),
    Purple(tintedScheme(hue = 265f, accent = AppColours.AccentPurple)),
    Orange(tintedScheme(hue = 22f, accent = AppColours.AccentOrange));

    val isSkin: Boolean get() = skin != null

    val label: String get() = title ?: name

    val isLight: Boolean get() = colorScheme.isLight

    /** The bottom bar's colour, for Android's own button bar under it. */
    val bottomBarArgb: Int get() = colorScheme.surfaceDim.toArgb()
}

@Composable
fun AppTheme(
    themeSettings: ThemeSettings = koinInject(),
    content: @Composable () -> Unit
) {
    val theme by themeSettings.theme.collectAsState()
    AppTheme(theme, content)
}

/** One given theme, whatever is picked in the app. */
@Composable
fun AppTheme(theme: AppColorTheme, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppColorTheme provides theme) {
        MaterialTheme(
            colorScheme = theme.colorScheme,
            shapes = if (theme.skin?.isPixel == true) SquareShapes else MaterialTheme.shapes,
            typography = if (theme.skin?.isPixel == true) pixelTypography(theme.colorScheme) else appTypography(theme.colorScheme),
            content = content
        )
    }
}

// A cover's colour as a background. It stays Unspecified until it's extracted, so the theme background shows until then.
// Extracted colours are always dark, so a light theme uses a pale version that its dark text reads on.
@Composable
@ReadOnlyComposable
fun Color.orThemeBackground(): Color = when {
    // A skin keeps its own colours, whatever is playing.
    isUnspecified || isSkinned -> MaterialTheme.colorScheme.background
    MaterialTheme.colorScheme.isLight -> lerp(this, Color.White, 0.75f)
    else -> this
}