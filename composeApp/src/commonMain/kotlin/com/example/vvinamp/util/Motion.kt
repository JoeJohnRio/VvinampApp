package com.example.vvinamp.util

import androidx.compose.runtime.Composable

/** True when animations are turned off or reduced on the device. */
@Composable
expect fun isMotionReduced(): Boolean
