package pt.umaia.cesto.data

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import pt.umaia.cesto.MainActivity
import pt.umaia.cesto.R

private const val CANAL = "sms"

fun podeAvisar(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

@Suppress("MissingPermission")
fun avisar(context: Context, titulo: String, texto: String) {
    if (!podeAvisar(context)) return
    val avisos = NotificationManagerCompat.from(context)
    avisos.createNotificationChannel(
        NotificationChannelCompat.Builder(CANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName("Alterações por SMS")
            .build()
    )
    val abrir = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
    )
    val aviso = NotificationCompat.Builder(context, CANAL)
        .setSmallIcon(R.drawable.ic_sms)
        .setContentTitle(titulo)
        .setContentText(texto)
        .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
        .setContentIntent(abrir)
        .setAutoCancel(true)
        .build()
    avisos.notify(System.currentTimeMillis().toInt(), aviso)
}
