package com.example.vvinamp.ui.widget.playback

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.vvinamp.ui.main.playback.SoundSpectrum
import com.example.vvinamp.ui.theme.AppColours
import com.example.vvinamp.ui.theme.LocalAppColorTheme
import com.example.vvinamp.ui.theme.Skin
import com.example.vvinamp.util.isMotionReduced
import kotlin.math.ceil

private const val MaxBars = 64

private val Skin.barPitch: Dp
    get() = when (this) {
        Skin.Metal -> 4.dp
        Skin.Neon -> 10.dp
        Skin.Arcade -> 12.dp
        Skin.Gloss -> 6.dp
    }

/** Bars that follow the song. They stand still when nothing plays, and for people who turned animations off. */
@Composable
fun LevelBars(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val skin = LocalAppColorTheme.current.skin ?: return
    val isMoving = isPlaying && !isMotionReduced()

    BoxWithConstraints(modifier) {
        val count = (maxWidth / skin.barPitch).toInt().coerceIn(1, MaxBars)
        val meter = remember(count) { LevelMeter(count) }
        var frame by remember { mutableLongStateOf(0L) }

        LaunchedEffect(meter, isMoving) {
            var last = withFrameMillis { it }
            while (isMoving || !meter.isAtRest) {
                withFrameMillis { now ->
                    val targets = when {
                        !isMoving -> null
                        SoundSpectrum.update() -> spectrumLevels(count, SoundSpectrum.binHz, SoundSpectrum::decibels)
                        else -> timerLevels(count, now)
                    }
                    meter.advance(targets, seconds = (now - last) / 1000f)
                    last = now
                    frame = now
                }
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            // Redraws on every frame the meter moves; its arrays aren't Compose state.
            frame
            when (skin) {
                Skin.Metal -> drawMetalBars(meter)
                Skin.Neon -> drawSkyline(meter)
                Skin.Arcade -> drawBlocks(meter)
                Skin.Gloss -> drawGlossBars(meter)
            }
        }
    }
}

// Thin bars from green to red, each with a small cap that falls slowly.
private fun DrawScope.drawMetalBars(meter: LevelMeter) {
    val gap = 1.dp.toPx()
    val block = Size(size.width / meter.count - gap, 2.dp.toPx())
    val rowHeight = block.height + gap
    val rows = (size.height / rowHeight).toInt()
    repeat(meter.count) { bar ->
        val left = bar * (block.width + gap)
        fun row(row: Int, color: Color) =
            drawRect(color, Offset(left, size.height - (row + 1) * rowHeight + gap), block)
        // The top row is left for the cap.
        val lit = ceil(meter.levels[bar] * (rows - 1)).toInt()
        repeat(lit) { row(it, AppColours.SkinBars.at(it / (rows - 1f))) }
        row(ceil(meter.caps[bar] * (rows - 1)).toInt(), AppColours.SkinBarCap)
    }
}

// How tall each building is. The pattern repeats across a wide skyline.
private val BuildingHeights = floatArrayOf(0.62f, 0.85f, 0.7f, 1f, 0.55f, 0.78f, 0.92f, 0.66f, 0.88f, 0.5f, 0.96f, 0.74f)

// Every bar is a building. The louder its pitch, the more floors have their lights on.
private fun DrawScope.drawSkyline(meter: LevelMeter) {
    val gap = 2.dp.toPx()
    val roof = 1.dp.toPx()
    val window = Size(2.dp.toPx(), 2.dp.toPx())
    val floorHeight = 4.dp.toPx()
    val buildingWidth = size.width / meter.count - gap
    val windows = (buildingWidth / (2 * window.width)).toInt().coerceAtLeast(1)
    val margin = (buildingWidth - (2 * windows - 1) * window.width) / 2

    repeat(meter.count) { bar ->
        val height = size.height * BuildingHeights[bar % BuildingHeights.size]
        val left = bar * (buildingWidth + gap)
        val top = size.height - height
        drawRect(AppColours.NeonButton, Offset(left, top), Size(buildingWidth, height))
        drawRect(AppColours.NeonCyan, Offset(left, top), Size(buildingWidth, roof))

        val floors = ((height - 2 * roof) / floorHeight).toInt()
        val lit = ceil(meter.levels[bar] * floors).toInt()
        repeat(floors) { floor ->
            val color = when {
                floor >= lit -> AppColours.NeonNight
                // Some floors are signs.
                (bar * 5 + floor * 3) % 7 == 0 -> AppColours.NeonPink
                else -> AppColours.NeonCyan
            }
            repeat(windows) { column ->
                drawRect(
                    color,
                    Offset(left + margin + column * 2 * window.width, size.height - (floor + 1) * floorHeight + roof),
                    window
                )
            }
        }
    }
}

// Thick blocks in three flat colours. The bottom row stays lit, so the bars are still there when nothing plays.
private fun DrawScope.drawBlocks(meter: LevelMeter) {
    val gap = 2.dp.toPx()
    val rows = (size.height / 7.dp.toPx()).toInt().coerceAtLeast(3)
    val block = Size(size.width / meter.count - gap, size.height / rows - gap)
    repeat(meter.count) { bar ->
        repeat(ceil(meter.levels[bar] * rows).toInt().coerceAtLeast(1)) { row ->
            drawRect(
                color = when {
                    row >= rows * 0.75f -> AppColours.ArcadeRed
                    row >= rows * 0.4f -> AppColours.ArcadeYellow
                    else -> AppColours.ArcadeBlue
                },
                topLeft = Offset(bar * (block.width + gap), size.height - (row + 1) * (block.height + gap) + gap),
                size = block
            )
        }
    }
}

// Smooth bars in one piece, dark green at the foot and lighter towards the top, with a rounded tip. A thin line stays
// when nothing plays.
private fun DrawScope.drawGlossBars(meter: LevelMeter) {
    val gap = 2.dp.toPx()
    val width = size.width / meter.count - gap
    val tip = CornerRadius(width / 2, width / 2)
    val floor = 2.dp.toPx()
    val brush = Brush.verticalGradient(AppColours.GlossBars.reversed(), startY = 0f, endY = size.height)
    repeat(meter.count) { bar ->
        val height = (meter.levels[bar] * size.height).coerceAtLeast(floor)
        drawRoundRect(brush, Offset(bar * (width + gap), size.height - height), Size(width, height), tip)
    }
}

/** The colour at [fraction] (0f..1f) of a gradient. */
private fun List<Color>.at(fraction: Float): Color {
    val position = fraction * lastIndex
    val index = position.toInt().coerceAtMost(lastIndex - 1)
    return lerp(this[index], this[index + 1], position - index)
}
