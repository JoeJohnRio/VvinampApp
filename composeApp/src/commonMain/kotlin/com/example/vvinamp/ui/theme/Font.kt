package com.example.vvinamp.ui.theme
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


// Figtree (SIL Open Font License, see licenses/Figtree-OFL.txt). Each weight uses the next heavier file, as the app's text was designed that way.
@Composable
fun appFontFamily() = FontFamily(
    Font(Res.font.figtree_bold, FontWeight.Normal),
    Font(Res.font.figtree_light, FontWeight.Light),
    Font(Res.font.figtree_medium, FontWeight.Medium),
    Font(Res.font.figtree_black, FontWeight.Bold),
)

// VT323 scaled up 1.25x (its units per em went from 1000 to 800), so it's about as tall as the main font at the same size.
// Its ligatures are off (liga renamed to dlig), because they smudge "ff" into one shape.
@Composable
fun pixelFontFamily() = FontFamily(Font(Res.font.vt323))

/** Includes the Material styles the app doesn't set itself, so no text is left in the system font. */
@Composable
fun pixelTypography(colorScheme: ColorScheme): Typography {
    val pixel = pixelFontFamily()
    return appTypography(colorScheme, pixel).run {
        copy(
            headlineSmall = headlineSmall.copy(fontFamily = pixel),
            titleMedium = titleMedium.copy(fontFamily = pixel),
            bodySmall = bodySmall.copy(fontFamily = pixel),
            labelLarge = labelLarge.copy(fontFamily = pixel),
        )
    }
}

@Composable
fun appTypography(
    colorScheme: ColorScheme,
    fontFamily: FontFamily = appFontFamily()
) = Typography(
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = colorScheme.inversePrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = colorScheme.inversePrimary
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 14.sp,
        color = colorScheme.inversePrimary
    ),
    displayMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = colorScheme.inversePrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = colorScheme.inversePrimary
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        color = colorScheme.inversePrimary
    )
)

@Composable
fun TSBodyMediumWhite(): TextStyle {
    return MaterialTheme.typography.bodyMedium.copy(
        color = MaterialTheme.colorScheme.inversePrimary
    )
}

@Composable
fun TSLabelMediumWhite(): TextStyle {
    return MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.inversePrimary
    )
}

@Composable
fun TSHeadlineMediumWhite(): TextStyle {
    return MaterialTheme.typography.headlineMedium.copy(
        color = MaterialTheme.colorScheme.inversePrimary
    )
}

@Composable
fun TSDisplayMediumWhite(): TextStyle {
    return MaterialTheme.typography.displayMedium.copy(
        color = MaterialTheme.colorScheme.inversePrimary
    )
}
