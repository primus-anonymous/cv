package com.neocaptainnemo.cv.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri
import com.neocaptainnemo.cv.R

fun Context.openUrl(url: String) {
    if (url.isBlank()) return
    safeStartActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
}

fun Context.openEmail(email: String) {
    if (email.isBlank()) return
    val intent = Intent(
        Intent.ACTION_SENDTO,
        Uri.fromParts("mailto", email, null)
    ).apply {
        putExtra(Intent.EXTRA_SUBJECT, getString(R.string.mail_subject))
    }
    safeStartActivity(Intent.createChooser(intent, getString(R.string.mail_chooser)))
}

fun Context.dialPhone(phone: String) {
    if (phone.isBlank()) return
    val intent = Intent(
        Intent.ACTION_DIAL,
        Uri.fromParts("tel", phone, null)
    )
    safeStartActivity(intent)
}

fun Context.openTelegram(username: String) {
    if (username.isBlank()) return
    openUrl("https://t.me/$username")
}

fun Context.shareText(text: String) {
    if (text.isBlank()) return
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    safeStartActivity(Intent.createChooser(sendIntent, getString(R.string.action_share)))
}

private fun Context.safeStartActivity(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.cant_help_it, Toast.LENGTH_SHORT).show()
    }
}
