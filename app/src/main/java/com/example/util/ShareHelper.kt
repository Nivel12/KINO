package com.example.util

import android.content.Context
import android.content.Intent

object ShareHelper {
    fun shareViaWhatsApp(context: Context, message: String, chooserTitle: String) {
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedWhatsApp = runCatching {
            context.startActivity(whatsappIntent)
        }.isSuccess

        if (!openedWhatsApp) {
            sharePlainText(context, message, chooserTitle)
        }
    }

    fun sharePlainText(context: Context, message: String, chooserTitle: String) {
        val generic = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, chooserTitle)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(generic, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }
}
