package com.example.vvinamp.util

import androidx.compose.ui.Modifier

// For controls a mouse drags directly, such as a slider or a reorder handle. On web, index.html turns
// other mouse drags into scrolling; a press that starts on one of these stays a real drag.
expect fun Modifier.takesMouseDrag(): Modifier
