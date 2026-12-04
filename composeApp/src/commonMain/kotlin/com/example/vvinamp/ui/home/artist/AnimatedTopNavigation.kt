package com.example.vvinamp.ui.home.artist
import vvinampapp.composeapp.generated.resources.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vvinamp.ui.theme.TSDisplayMediumWhite
import com.example.vvinamp.ui.theme.isLight
import com.example.vvinamp.util.getMiddleColor

import com.example.vvinamp.ui.theme.TSHeadlineMediumWhite
import com.example.vvinamp.util.PaddingSizeUtil.TopBarHeight
import org.jetbrains.compose.resources.DrawableResource


@Composable
fun AnimatedTopNavigation(
    innerPadding: PaddingValues,
    title: String,
    topBarAlpha: Float,
    imageVector: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    onBackClick: () -> Unit,
    topBarNameAlpha: Float,
    topBarColor: Color
) {
    val surfaceHeight = TopBarHeight + innerPadding.calculateTopPadding()
    Surface(
        color = getMiddleColor(
            firstColor = topBarColor,
            secondColor = MaterialTheme.colorScheme.background
        ).copy(
            alpha = topBarAlpha
        ),
        contentColor = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .height(surfaceHeight)
    ) {
        Box(
            modifier = Modifier
                .padding(top = innerPadding.calculateTopPadding()),
            contentAlignment = Alignment.BottomCenter // Aligns the Row to the bottom
        ) {
            TopBarCircleButton(
                modifier = Modifier.align(Alignment.CenterStart),
                imageVector = imageVector,
                contentDescription = "Back",
                // Only the light theme needs it here: its dark arrow disappears on a dark photo.
                circleAlpha = if (MaterialTheme.colorScheme.isLight) 1f - topBarAlpha else 0f,
                onClick = onBackClick
            )

            Text(
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer {
                        this.alpha = topBarNameAlpha
                    },
                text = title,
                style = TSHeadlineMediumWhite().copy(
                    fontSize = 15.sp
                )
            )

        }
    }
}

@Composable
fun AnimatedTopSlidingNameNavigation(
    innerPadding: PaddingValues,
    title: String,
    topBarAlpha: Float,
    imageVector: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
    onBackClick: () -> Unit,
    titleProgress: Float,
    topBarColor: Color,
    onMoreClick: (() -> Unit)? = null
) {
    val surfaceHeight = TopBarHeight + innerPadding.calculateTopPadding()
    Surface(
        color = getMiddleColor(
            firstColor = topBarColor,
            secondColor = MaterialTheme.colorScheme.background
        ).copy(
            alpha = topBarAlpha
        ),
        contentColor = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .height(surfaceHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds() // hides the title while it sits below the bar
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            TopBarCircleButton(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp),
                imageVector = imageVector,
                contentDescription = "Back",
                circleAlpha = 1f - topBarAlpha,
                onClick = onBackClick
            )

            Text(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 64.dp)
                    .graphicsLayer {
                        val hiddenOffset = 40.dp.toPx()
                        this.translationY = hiddenOffset * (1f - titleProgress)
                    },
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TSHeadlineMediumWhite().copy(
                    fontSize = 18.sp
                )
            )

            if (onMoreClick != null) {
                TopBarCircleButton(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp),
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    circleAlpha = 1f - topBarAlpha,
                    onClick = onMoreClick
                )
            }
        }
    }
}

// The circle keeps the icon readable over any cover (dark behind a white icon, white behind a dark one); it fades out as the bar fills in.
@Composable
private fun TopBarCircleButton(
    imageVector: ImageVector,
    contentDescription: String,
    circleAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val maxAlpha = if (colorScheme.isLight) 0.7f else 0.35f
    IconButton(onClick = onClick, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(colorScheme.surfaceDim.copy(alpha = maxAlpha * circleAlpha), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = imageVector, contentDescription = contentDescription)
        }
    }
}
