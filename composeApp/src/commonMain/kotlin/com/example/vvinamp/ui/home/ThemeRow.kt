package com.example.vvinamp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vvinamp.ui.theme.AppColorTheme
import com.example.vvinamp.ui.theme.AppTheme
import com.example.vvinamp.ui.theme.LocalAppColorTheme
import com.example.vvinamp.ui.theme.TSLabelMediumWhite
import com.example.vvinamp.ui.theme.bevel
import com.example.vvinamp.ui.theme.cornerShape
import com.example.vvinamp.ui.theme.isSkinned
import com.example.vvinamp.ui.theme.roundShape

/** Shows on Home that the app has themes: a tap changes the whole app right there. */
@Composable
internal fun ThemeRow(
    onSelect: (AppColorTheme) -> Unit,
    onClose: () -> Unit
) {
    val selected = LocalAppColorTheme.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(24.dp).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("Pick a look", Modifier.weight(1f).semantics { heading() })
            // Taller than the row, so it's easy to tap without pushing the sections apart.
            IconButton(onClick = onClose, modifier = Modifier.requiredSize(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Hide themes",
                    tint = MaterialTheme.colorScheme.surfaceBright,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            modifier = Modifier.selectableGroup(),
            // All six fit next to each other in the web build's column.
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(AppColorTheme.entries) { theme ->
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .clip(cornerShape(8.dp))
                        .selectable(
                            selected = theme == selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(theme) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppTheme(theme) { ThemePreview(isSelected = theme == selected) }
                    Text(
                        text = theme.label,
                        style = TSLabelMediumWhite().copy(fontSize = 12.sp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** A tiny player in the theme around it: a song's title and artist, and a play button. */
@Composable
private fun ThemePreview(isSelected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val shape = cornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(shape)
            .background(colors.surfaceContainerHigh)
            // Keeps a preview visible on a page of the same colour. A skin has its metal edges for that.
            .then(if (isSkinned) Modifier else Modifier.border(1.dp, colors.outline, shape))
            .bevel(raised = false, shape = shape)
            .padding(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(width = 36.dp, height = 5.dp).background(colors.inversePrimary, roundShape()))
            Box(Modifier.size(width = 24.dp, height = 4.dp).background(colors.surfaceBright, roundShape()))
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(26.dp)
                .background(colors.primary, roundShape())
                .bevel(shape = roundShape()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Default.Check else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
