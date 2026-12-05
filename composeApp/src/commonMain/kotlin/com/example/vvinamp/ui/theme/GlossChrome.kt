package com.example.vvinamp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

// Skin '01's desktop: a sky with a green hill behind the app, the screens in one window with a blue frame, blue title
// bars and a blue taskbar. The hill and sky are our own drawing.

val isGloss: Boolean
    @Composable @ReadOnlyComposable get() = LocalAppColorTheme.current.skin == Skin.Gloss

private val WindowShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)

/** On Skin '01, puts [content] in a window on the desktop. Other themes show it as it is. */
@Composable
fun GlossDesktop(content: @Composable BoxScope.() -> Unit) {
    // The same two boxes on every theme, so the screens keep their state when the theme changes.
    val gloss = isGloss
    Box(Modifier.fillMaxSize().then(if (gloss) Modifier.drawBehind { drawWallpaper() } else Modifier)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (gloss) {
                        Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(start = 8.dp, end = 8.dp, top = 28.dp)
                            .clip(WindowShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(3.dp, AppColours.GlossFrame, WindowShape)
                    } else Modifier
                ),
            content = content
        )
    }
}

private fun DrawScope.drawWallpaper() {
    drawRect(Brush.verticalGradient(AppColours.GlossSky, endY = size.height * 0.62f))
    // The clouds float in the strip of sky above the window.
    fun cloud(x: Float, y: Float, width: Float) {
        val puff = Color.White.copy(alpha = 0.75f)
        drawOval(puff, Offset(size.width * x, y), Size(width, width * 0.22f))
        drawOval(puff, Offset(size.width * x + width * 0.25f, y - width * 0.08f), Size(width * 0.45f, width * 0.24f))
    }
    cloud(0.06f, 12.dp.toPx(), 90.dp.toPx())
    cloud(0.62f, 7.dp.toPx(), 70.dp.toPx())
    val top = size.height * 0.55f
    val hill = Path().apply {
        moveTo(0f, top + size.height * 0.08f)
        quadraticTo(size.width * 0.45f, top - size.height * 0.06f, size.width, top + size.height * 0.04f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(hill, Brush.verticalGradient(AppColours.GlossHill, startY = top - size.height * 0.03f, endY = size.height))
}

/** On Skin '01, a glossy blue title bar behind the modifier's element. Nothing on other themes. */
@Composable
@ReadOnlyComposable
fun Modifier.titleBar(): Modifier = if (isGloss) background(Brush.verticalGradient(AppColours.GlossTitle)) else this

/** Text and icons inside [titleBar] turn white on Skin '01. */
@Composable
fun TitleBarColors(content: @Composable () -> Unit) {
    val white = Color.White
    val colors = MaterialTheme.colorScheme
    MaterialTheme(
        colorScheme = if (isGloss) {
            colors.copy(
                inversePrimary = white, onBackground = white, onSurface = white, onSurfaceVariant = white,
                outline = white, surfaceBright = white
            )
        } else colors,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
        content = content
    )
}

private val TitleButtonShape = RoundedCornerShape(3.dp)

/** On Skin '01, an icon on a title bar sits on a small glossy blue button. */
@Composable
@ReadOnlyComposable
fun Modifier.titleBarButton(): Modifier = if (!isGloss) this else this
    .size(30.dp)
    .background(Brush.verticalGradient(AppColours.GlossTitleButton), TitleButtonShape)
    .border(1.dp, Color.White.copy(alpha = 0.85f), TitleButtonShape)
    .padding(4.dp)

/** On Skin '01, a section's title on a blue strip, like the boxes beside a desktop's file windows. */
@Composable
@ReadOnlyComposable
fun Modifier.sectionStrip(): Modifier = if (!isGloss) this else this
    .background(Brush.verticalGradient(AppColours.GlossSection), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
    .padding(horizontal = 10.dp, vertical = 5.dp)

/** Skin '01's taskbar. */
val GlossTaskbar = Brush.verticalGradient(AppColours.GlossTaskbar)
