package br.com.encontreinashopee.messaging

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.com.encontreinashopee.MainActivity
import br.com.encontreinashopee.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Recebe pushes do Firebase com o app aberto. Com o app em segundo plano o próprio
 * Firebase mostra a notificação usando o ícone e o canal declarados no manifesto.
 *
 * Envie a chave "url" nos dados da mensagem para abrir a oferta direto ao tocar.
 */
class OffersMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        showNotification(
            title = notification.title,
            body = notification.body,
            url = message.data[DATA_URL]
        )
    }

    override fun onNewToken(token: String) {
        // Sem backend próprio: os envios são feitos por tópico/console, então nada a registrar.
    }

    @SuppressLint("MissingPermission") // verificada em canNotify()
    private fun showNotification(title: String?, body: String?, url: String?) {
        if (!canNotify()) return

        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (!url.isNullOrBlank()) putExtra(MainActivity.EXTRA_OFFER_URL, url)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, getString(R.string.notification_channel_id))
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(this, R.color.brand_orange))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Id diferente por notificação: uma oferta nova não apaga a anterior.
        NotificationManagerCompat.from(this).notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private companion object {
        const val DATA_URL = "url"
    }
}

object NotificationChannels {

    /** Tópico do FCM com o aviso de ofertas e cupons novos. */
    const val TOPIC_NOVIDADES = "novidades"

    /** Cria o canal de notificações uma vez, na abertura do app. */
    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            context.getString(R.string.notification_channel_id),
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
