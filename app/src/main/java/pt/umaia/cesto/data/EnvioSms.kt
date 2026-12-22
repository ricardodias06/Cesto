package pt.umaia.cesto.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import pt.umaia.cesto.data.model.Alteracao

suspend fun enviarPorSms(
    porEnviar: Flow<List<Alteracao>>,
    semInternet: StateFlow<Boolean>,
    enviar: suspend (List<Alteracao>) -> Boolean,
    juntarMais: suspend () -> Unit,
    esperar: suspend () -> Unit,
) {
    val paraSms = combine(porEnviar, semInternet) { alteracoes, sem -> if (sem) alteracoes else emptyList() }
    while (true) {
        paraSms.first { it.isNotEmpty() }
        juntarMais()
        val lote = paraSms.first()
        if (lote.isNotEmpty() && !enviar(lote)) esperar()
    }
}
