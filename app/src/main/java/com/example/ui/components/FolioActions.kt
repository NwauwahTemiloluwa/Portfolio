package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.PortfolioItem

object FolioActions {

    fun sharePortfolioItem(context: Context, item: PortfolioItem) {
        val shareText = buildString {
            append(item.title)
            append("\n")
            append("${item.category.displayName} · ${item.displayDate} · ${item.readTimeMinutes} min read")
            append("\n\n")
            append(item.summary)
            if (item.liveUrl.isNotBlank()) {
                append("\n\n")
                append(item.liveUrl)
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(intent, "Share ${item.category.displayName.lowercase()}")
        runCatching { context.startActivity(chooser) }
    }

    fun shareJsonText(context: Context, json: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "Folio portfolio backup")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        val chooser = Intent.createChooser(intent, "Export Folio JSON")
        runCatching { context.startActivity(chooser) }
    }

    fun openExternalUrl(context: Context, url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = Uri.parse(normalized)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun sendEmail(context: Context, email: String, subject: String = "Portfolio inquiry") {
        val uri = Uri.parse("mailto:$email?subject=${Uri.encode(subject)}")
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        runCatching { context.startActivity(intent) }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        manager?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
