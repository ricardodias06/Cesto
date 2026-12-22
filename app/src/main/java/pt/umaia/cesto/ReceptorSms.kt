package pt.umaia.cesto

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.phone.SmsRetriever
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RegistoSync
import pt.umaia.cesto.data.RepositorioSms
import pt.umaia.cesto.data.escutarSms
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.ModoSms

class ReceptorSms : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != SmsRetriever.SMS_RETRIEVED_ACTION) return
        val texto = intent.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE)
        val app = context.applicationContext as CestoApp
        val resultado = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val preferencias = Preferencias(app)
                val lista = preferencias.lista.first()
                val modo = preferencias.modoSms.first()
                if (lista?.abordagem == Abordagem.B && (modo == ModoSms.LIGADO || modo == ModoSms.SO_RECEBE)) {
                    escutarSms(app)
                    RegistoSync.abordagem = Abordagem.B
                    if (texto != null) RepositorioSms.receber(app, texto, lista.codigo, app.baseDados.fila())
                }
            } finally {
                resultado.finish()
            }
        }
    }
}
