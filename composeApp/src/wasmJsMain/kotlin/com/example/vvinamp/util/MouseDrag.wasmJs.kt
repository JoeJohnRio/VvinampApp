package com.example.vvinamp.util

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

// index.html clears this flag on every press, before Compose sees it, and reads it on the first move.
@JsFun("() => { window.vvTakesMouseDrag = true; }")
private external fun markPressTakesMouseDrag()

actual fun Modifier.takesMouseDrag(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) markPressTakesMouseDrag()
        }
    }
}
