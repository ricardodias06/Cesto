package pt.umaia.cesto.data

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import android.telephony.SmsManager
import android.util.Base64
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

private const val SMS_SAIU = "pt.umaia.cesto.SMS_SAIU"
private val pedidos = AtomicInteger()

fun mandaSms(context: Context): Boolean =
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)

fun podeMandarSms(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

fun escutarSms(context: Context) {
    SmsRetriever.getClient(context).startSmsRetriever()
}

suspend fun mandarSms(context: Context, numero: String, texto: String): Boolean =
    suspendCancellableCoroutine { continuacao ->
        val pedido = pedidos.incrementAndGet()
        val acao = "$SMS_SAIU.$pedido"
        val ouvinte = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                context.unregisterReceiver(this)
                if (continuacao.isActive) continuacao.resume(resultCode == Activity.RESULT_OK)
            }
        }
        ContextCompat.registerReceiver(context, ouvinte, IntentFilter(acao), ContextCompat.RECEIVER_NOT_EXPORTED)
        continuacao.invokeOnCancellation { runCatching { context.unregisterReceiver(ouvinte) } }
        val aoSair = PendingIntent.getBroadcast(
            context, pedido, Intent(acao).setPackage(context.packageName),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT,
        )
        try {
            gestorSms(context).sendTextMessage(numero, null, texto, aoSair, null)
        } catch (e: RuntimeException) {
            runCatching { context.unregisterReceiver(ouvinte) }
            if (continuacao.isActive) continuacao.resume(false)
        }
    }

@Suppress("DEPRECATION")
private fun gestorSms(context: Context): SmsManager =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(SmsManager::class.java)
    else SmsManager.getDefault()

fun codigoDaApp(context: Context): String {
    val texto = "${context.packageName} ${assinaturaDaApp(context).toCharsString()}"
    val resumo = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
    return Base64.encodeToString(resumo, Base64.NO_WRAP).take(11)
}

@Suppress("DEPRECATION")
private fun assinaturaDaApp(context: Context): Signature {
    val pacotes = context.packageManager
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        return pacotes.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures!!.first()
    }
    val info = pacotes.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
    return info.signingInfo!!.apkContentsSigners.first()
}
