package com.example.vvinamp.util

import kotlinx.browser.window

actual fun appUrl(): String = window.location.origin + window.location.pathname

// Uses the browser's share sheet where there is one (phones, Safari, Chrome on a Mac); otherwise copies
// the link. Returns false when it copied instead. Runs inside the click, which both browser APIs require.
// The text goes in as the title, not glued to the link: the Mac sheet's Copy joined them with a space, so
// a pasted link carried the song name into the address.
@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(text, link) => {
        if (navigator.share) {
            navigator.share({ title: text, url: link }).catch(() => {});
            return true;
        }
        navigator.clipboard.writeText(link);
        return false;
    }"""
)
private external fun shareOrCopy(text: String, link: String): Boolean

actual fun openShareSheet(text: String, link: String, note: String?) {
    val opened = shareOrCopy(text, link)
    val message = listOfNotNull(if (opened) null else "Link copied.", note).joinToString(" ")
    if (message.isNotEmpty()) showToast(message)
}
