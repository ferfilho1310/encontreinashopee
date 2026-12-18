package br.com.encontreinashopee.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import br.com.encontreinashopee.R

object ExternalLinks {
    const val TIKTOK = "https://www.tiktok.com/@achadinhosincriveis_37"
}

/** Abre o link no app certo (Shopee, TikTok ou navegador) sem derrubar o app se nada puder abrir. */
fun Context.openUrl(url: String?) {
    if (url.isNullOrBlank()) return
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.trim().toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.error_open_link, Toast.LENGTH_SHORT).show()
    }
}
