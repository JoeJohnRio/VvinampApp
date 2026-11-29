package com.example.vvinamp.util

actual fun appUrl(): String = "https://vvinamp.vercel.app/"

// shortcut: iOS isn't built for now, so sharing isn't wired to the iOS share sheet.
actual fun openShareSheet(text: String, link: String, note: String?) {
    showToast("Coming soon")
}
