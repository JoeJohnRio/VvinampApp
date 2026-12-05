package com.example.vvinamp.ui.theme

import androidx.compose.ui.graphics.Color

//object AppColor {
//    val GrayB3 = Color(0xFFB4B3B3)
//    val LightGrayD3 = Color(0xFFD6D6D6)
//    val DarkGrayD3 = Color(0xFF787878)
//    val RedC1 = Color(0xFFC1071E)
//    val RedEF = Color(0xFFEF525E)
//}

// The raw palette. Only Theme.kt reads it; screens use MaterialTheme.colorScheme so a new theme only needs a new colour scheme.
object AppColours {
    val PrimaryGreen = Color(0xFF1DB954)
    val AccentBlue = Color(0xFF5AA9FF)
    val AccentPurple = Color(0xFFB794FF)
    val AccentOrange = Color(0xFFFF9248)
    // Opposite of PrimaryGreen on the colour wheel.
    val AccentMagenta = Color(0xFFAB1476)
    // Destructive actions like Delete; light enough to read on the dark sheets (about 5:1).
    val DestructiveRed = Color(0xFFF15E6C)
    val OnPrimaryBlack = Color(0xff121212)
    val Outline = Color(0xFF808080)
    val OffWhite = Color(0xFFF5F5F5)
    val BackgroundBlack = Color(0xFF121212)
    val SurfaceBlack = Color(0xFF111111)
    val PitchBlack = Color(0xFF000000)
    val SurfaceBrightBlack = Color(0xffB3B3B3)
    val SurfaceContainerHighestBlack = Color(0xFF777777)
    val SurfaceContainerHighBlack = Color(0xFF252525)
    val SurfaceContainerBlack = Color(0xff292929)
    val SurfaceContainerLow = Color(0xff1f1f1f)
    // Header of a playlist with no songs, as Spotify does.
    val SurfaceVariant = Color(0xff474747)
    val Secondary = Color(0xff3e3e3e)
    // Flipping these exactly would leave text too faint, so they are set by hand.
    val InvertedOutline = Color(0xFF666666)
    val InvertedIcon = Color(0xFF3A3A3A)
    val InvertedContainerHighest = Color(0xFFB0B0B0)
    val InvertedError = Color(0xFFAE2118)
    val InvertedErrorContainer = Color(0xFFF6D5D2)
    // Skin '98: navy metal, green digits on a black display, and a gold slider.
    val SkinMetalDark = Color(0xFF12121E)
    val SkinMetal = Color(0xFF1E1E32)
    val SkinMetalLow = Color(0xFF24243A)
    val SkinMetalMid = Color(0xFF292942)
    val SkinMetalHigh = Color(0xFF2F2F4A)
    val SkinButton = Color(0xFF3F3F5E)
    val SkinGroove = Color(0xFF484868)
    val SkinText = Color(0xFFF0F1F8)
    val SkinTextSoft = Color(0xFFC4C8DA)
    val SkinTextMuted = Color(0xFFA6ABC4)
    val SkinDigits = Color(0xFF00E400)
    val SkinGold = Color(0xFFE0BC62)
    val SkinGoldDark = Color(0xFF6E5A2C)
    val SkinPlaying = Color(0xFF1A34D9)
    val SkinDisplay = Color(0xFF000000)
    val SkinError = Color(0xFFFF8A93)
    val SkinBars = listOf(Color(0xFF1FC412), Color(0xFFB8DC10), Color(0xFFF0A810), Color(0xFFEF3A18))
    val SkinBarCap = Color(0xFFB4B8CC)

    // Neon City: an indigo night, cyan light, pink signs and one orange lamp.
    val NeonNight = Color(0xFF0C0920)
    val NeonIndigo = Color(0xFF140F2E)
    val NeonIndigoLow = Color(0xFF1A1438)
    val NeonIndigoMid = Color(0xFF1F1842)
    val NeonIndigoHigh = Color(0xFF251D4E)
    val NeonButton = Color(0xFF33286A)
    val NeonGroove = Color(0xFF3C3078)
    val NeonText = Color(0xFFEAF6FF)
    val NeonTextSoft = Color(0xFFBFC6F0)
    val NeonTextMuted = Color(0xFFA6ADE0)
    val NeonPink = Color(0xFFFF4FA3)
    val NeonCyan = Color(0xFF3DE8FF)
    val NeonOrange = Color(0xFFFF9A3D)
    val NeonDisplay = Color(0xFF07051A)
    val NeonError = Color(0xFFFF8A7A)
    val NeonSignGlow = Color(0xFFFF2E93)

    // Arcade: a black screen with bright yellow, blue and red.
    val ArcadeBlack = Color(0xFF000000)
    val ArcadeLow = Color(0xFF0A0A12)
    val ArcadeMid = Color(0xFF0F0F1C)
    val ArcadeHigh = Color(0xFF141426)
    val ArcadeButton = Color(0xFF16247A)
    val ArcadeGroove = Color(0xFF24358F)
    val ArcadeTextSoft = Color(0xFFD2D4E6)
    val ArcadeTextMuted = Color(0xFFAFB2CC)
    val ArcadeYellow = Color(0xFFFFD91A)
    val ArcadeBlue = Color(0xFF3A6BFF)
    val ArcadeRed = Color(0xFFFF3B30)
    val ArcadeRedTile = Color(0xFFD31C1C)
    val ArcadeError = Color(0xFFFF7A70)
    val errorContainer = Color(0xFF270708)
    val onError = Color(0xFFC62828)
    val onErrorContainer = Color(0xFFF5F5F5)
}
