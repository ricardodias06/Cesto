package pt.umaia.cesto.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pt.umaia.cesto.data.model.Alteracao

suspend fun enviarPorOrdem(
    maisAntiga: Flow<Alteracao?>,
    ligado: Flow<Boolean>,
    enviar: suspend (Alteracao) -> Unit,
    confirmar: suspend (Alteracao) -> Unit,
    esperar: suspend () -> Unit,
) {
    while (true) {
        val alteracao = maisAntiga.filterNotNull().first()
        try {
            ligado.first { it }
            enviar(alteracao)
            confirmar(alteracao)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            esperar()
        }
    }
}

suspend fun enviarCadaLista(listas: Flow<List<String>>, enviarDaLista: suspend (String) -> Unit) =
    coroutineScope {
        val aEnviar = mutableSetOf<String>()
        listas.collect { codigos ->
            for (codigo in codigos) {
                if (aEnviar.add(codigo)) launch { enviarDaLista(codigo) }
            }
        }
    }
