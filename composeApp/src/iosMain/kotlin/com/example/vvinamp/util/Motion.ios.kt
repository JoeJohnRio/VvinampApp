package com.example.vvinamp.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
actual fun isMotionReduced(): Boolean = remember { UIAccessibilityIsReduceMotionEnabled() }
