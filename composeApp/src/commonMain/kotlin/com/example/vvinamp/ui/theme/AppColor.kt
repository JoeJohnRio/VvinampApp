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
    // Skin '98: blue-grey metal, a near-black display with yellow-green digits, and an amber slider.
    val SkinMetalDark = Color(0xFF14171C)
    val SkinMetal = Color(0xFF20242B)
    val SkinMetalLow = Color(0xFF262B33)
    val SkinMetalMid = Color(0xFF2B313A)
    val SkinMetalHigh = Color(0xFF303741)
    val SkinButton = Color(0xFF434C59)
    val SkinGroove = Color(0xFF4B5563)
    val SkinText = Color(0xFFF0F3F5)
    val SkinTextSoft = Color(0xFFC3CBD4)
    val SkinTextMuted = Color(0xFFA4AEBA)
    val SkinDigits = Color(0xFF9BE85C)
    val SkinAmber = Color(0xFFFFB02E)
    val SkinPlaying = Color(0xFF1D3BD1)
    val SkinDisplay = Color(0xFF090D08)
    val SkinError = Color(0xFFFF8A93)
    val errorContainer = Color(0xFF270708)
    val onError = Color(0xFFC62828)
    val onErrorContainer = Color(0xFFF5F5F5)
}
