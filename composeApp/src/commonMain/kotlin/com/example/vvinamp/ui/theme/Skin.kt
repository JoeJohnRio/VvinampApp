package com.example.vvinamp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// What a skin changes besides colours: corners, edges, the player's display and the level bars. Colour-only themes keep
// the round, flat look.

enum class Skin(
    /** The title and times on the song display. */
    val displayText: Color,
    /** A plain line around panels and buttons. Null for metal, which has light and dark edges instead. */
    val outline: BorderStroke? = null,
    /** Square corners and the pixel font. Gloss keeps rounded corners and the app's own font. */
    val isPixel: Boolean = true
) {
    Metal(displayText = AppColours.SkinDigits),
    Neon(displayText = AppColours.NeonCyan, outline = BorderStroke(1.dp, AppColours.NeonCyan.copy(alpha = 0.6f))),
    Arcade(displayText = AppColours.ArcadeYellow, outline = BorderStroke(2.dp, AppColours.ArcadeBlue)),
    Gloss(displayText = AppColours.GlossDisplayText, outline = BorderStroke(1.dp, AppColours.GlossLine), isPixel = false)
}

val LocalAppColorTheme = staticCompositionLocalOf { AppColorTheme.Green }

val isSkinned: Boolean
    @Composable @ReadOnlyComposable get() = LocalAppColorTheme.current.isSkin

/** The title's colour on the song display, or where a title would be on other themes. */
val displayText: Color
    @Composable @ReadOnlyComposable
    get() = LocalAppColorTheme.current.skin?.displayText ?: MaterialTheme.colorScheme.inversePrimary

private val SquareCorner = RoundedCornerShape(0.dp)

private val GlossCorner = 6.dp

private val isPixelSkin: Boolean
    @Composable @ReadOnlyComposable get() = LocalAppColorTheme.current.skin?.isPixel == true

/** Use instead of RoundedCornerShape, so a skin can square the corner off, or keep it small. */
@Composable
@ReadOnlyComposable
fun cornerShape(radius: Dp): CornerBasedShape = when (LocalAppColorTheme.current.skin) {
    null -> RoundedCornerShape(radius)
    Skin.Gloss -> RoundedCornerShape(minOf(radius, GlossCorner))
    else -> SquareCorner
}

/** Use instead of CircleShape, for the same reason. */
@Composable
@ReadOnlyComposable
fun roundShape(): CornerBasedShape = if (isPixelSkin) SquareCorner else CircleShape

// Sheets, dialogs and cards take their corners from here.
internal val SquareShapes = Shapes(SquareCorner, SquareCorner, SquareCorner, SquareCorner, SquareCorner)

private val BevelWidth = 2.dp
private val BevelLight = Color.White.copy(alpha = 0.28f)
private val BevelDark = Color.Black.copy(alpha = 0.6f)

/**
 * A skin's edge around a panel or button. On metal it stands out, or sinks in. Gloss follows [shape], so pass the shape
 * the element is drawn in. Nothing on other themes.
 */
@Composable
@ReadOnlyComposable
fun Modifier.bevel(raised: Boolean = true, shape: Shape = RectangleShape): Modifier {
    val skin = LocalAppColorTheme.current.skin ?: return this
    return when {
        skin == Skin.Gloss -> glossEdge(raised, shape)
        skin.outline != null -> border(skin.outline)
        else -> metalEdge(raised)
    }
}

// Light falls on the top half of a raised button, over its colour and label. Sunken panels only get the line.
private fun Modifier.glossEdge(raised: Boolean, shape: Shape): Modifier = drawWithContent {
    drawContent()
    val outline = shape.createOutline(size, layoutDirection, this)
    if (raised) drawOutline(outline, GlossShine)
    drawOutline(outline, AppColours.GlossLine, style = Stroke(1.dp.toPx()))
}

private val GlossShine = Brush.verticalGradient(
    0f to Color.White.copy(alpha = 0.32f),
    0.5f to Color.White.copy(alpha = 0.08f),
    0.5f to Color.Transparent,
)

private fun Modifier.metalEdge(raised: Boolean): Modifier = drawWithContent {
    drawContent()
    val edge = BevelWidth.toPx()
    val topLeft = if (raised) BevelLight else BevelDark
    val bottomRight = if (raised) BevelDark else BevelLight
    drawRect(topLeft, size = Size(size.width, edge))
    drawRect(topLeft, topLeft = Offset(0f, edge), size = Size(edge, size.height - edge))
    drawRect(bottomRight, topLeft = Offset(edge, size.height - edge), size = Size(size.width - edge, edge))
    drawRect(bottomRight, topLeft = Offset(size.width - edge, edge), size = Size(edge, size.height - 2 * edge))
}

/**
 * [bevel] for Material buttons under 48dp high. Those still reserve 48dp to tap, so an edge from a modifier would end up
 * around the empty space. On wide buttons the corners come out slanted, so use [bevel] there. Null on other themes.
 */
@Composable
@ReadOnlyComposable
fun bevelBorder(): BorderStroke? =
    LocalAppColorTheme.current.skin?.let { it.outline ?: BorderStroke(BevelWidth, BevelBrush) }

// Light above the line from the bottom left to the top right corner, dark below it.
private val BevelBrush = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val toEnd = 2 * size.width * size.height / (size.width * size.width + size.height * size.height)
        return LinearGradientShader(
            from = Offset.Zero,
            to = Offset(size.height * toEnd, size.width * toEnd),
            colors = listOf(BevelLight, BevelLight, BevelDark, BevelDark),
            colorStops = listOf(0f, 0.5f, 0.5f, 1f)
        )
    }
}

/** On metal, the ridges across an old window's title bar. Nothing on other themes. */
@Composable
@ReadOnlyComposable
fun Modifier.titleBarRidges(): Modifier = if (LocalAppColorTheme.current.skin != Skin.Metal) this else drawBehind {
    val line = 1.dp.toPx()
    val inset = 12.dp.toPx()
    val ridges = 4
    val step = 4.dp.toPx()
    val top = (size.height - step * (ridges - 1)) / 2
    repeat(ridges) { ridge ->
        val y = top + ridge * step
        drawRect(AppColours.SkinGold, topLeft = Offset(inset, y - line), size = Size(size.width - 2 * inset, line))
        drawRect(AppColours.SkinGoldDark, topLeft = Offset(inset, y), size = Size(size.width - 2 * inset, line))
    }
}

/** A skin's button. It sinks while it's pressed, and stays down while [isOn]. */
@Composable
fun SkinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOn: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDown = isPressed || isOn
    val shape = cornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (isDown) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.secondary
            )
            .bevel(raised = !isDown, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = LocalContentColor.current),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
