package com.example.vvinamp.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@JsFun("() => window.matchMedia('(prefers-reduced-motion: reduce)').matches")
private external fun prefersReducedMotion(): Boolean

@Composable
actual fun isMotionReduced(): Boolean = remember { prefersReducedMotion() }
