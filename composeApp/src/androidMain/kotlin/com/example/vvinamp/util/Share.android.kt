package com.example.vvinamp.util

import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual fun appUrl(): String = "https://vvinamp.vercel.app/"

private class ShareHelper : KoinComponent {
    val context: Context by inject()
}

actual fun openShareSheet(text: String, link: String, note: String?) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$text\n$link")
        putExtra(Intent.EXTRA_TITLE, text)
    }
    // Started from the application context, so the chooser needs its own task.
    ShareHelper().context.startActivity(
        Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    note?.let { showToast(it) }
}
