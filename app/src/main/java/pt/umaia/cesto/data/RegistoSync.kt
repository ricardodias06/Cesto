package pt.umaia.cesto.data

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.retryWhen

object RegistoSync {

    private const val ABORDAGEM = "A"

    fun evento(evento: String, sitio: String) {
        Log.i("RegistoSync", "evento=$evento sitio=$sitio abordagem=$ABORDAGEM t=${System.currentTimeMillis()}")
    }

    suspend fun ouvirMembros(codigo: String) {
        val vistos = mutableSetOf<String>()
        RepositorioListas.membros(codigo)
            .retryWhen { _, _ ->
                delay(5_000)
                true
            }
            .collect { membros ->
                for (uid in membros - vistos) evento("RECECAO", "listas/$codigo/membros/$uid")
                vistos += membros
            }
    }
}
