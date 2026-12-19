package pt.umaia.cesto.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.TipoAlteracao
import java.io.IOException

class EnvioTest {

    private fun alteracao(id: String) = Alteracao(
        id = id, codigo = "ABC234", produtoId = "p01", tipo = TipoAlteracao.MARCAR,
        autor = "uid-pessoa-1", autorNome = "Pessoa 1", hora = 1,
    )

    private val fila = MutableStateFlow(listOf(alteracao("1"), alteracao("2"), alteracao("3")))
    private val ligado = MutableStateFlow(true)
    private val passos = mutableListOf<String>()

    private fun CoroutineScope.comecar(enviar: suspend (Alteracao) -> Unit): Job =
        launch(start = CoroutineStart.UNDISPATCHED) {
            enviarPorOrdem(
                maisAntiga = fila.map { it.firstOrNull() },
                ligado = ligado,
                enviar = enviar,
                confirmar = { alteracao ->
                    passos += "confirma ${alteracao.id}"
                    fila.value = fila.value - alteracao
                },
                esperar = { passos += "espera" },
            )
        }

    private suspend fun deixarCorrer() = repeat(50) { yield() }

    @Test
    fun `envia por ordem e so passa a seguinte depois de confirmar`() = runBlocking {
        val envio = comecar { passos += "envia ${it.id}" }
        deixarCorrer()
        envio.cancel()

        assertEquals(
            listOf("envia 1", "confirma 1", "envia 2", "confirma 2", "envia 3", "confirma 3"),
            passos,
        )
    }

    @Test
    fun `sem rede nao envia nada e quando a rede volta envia tudo`() = runBlocking {
        ligado.value = false
        val envio = comecar { passos += "envia ${it.id}" }
        deixarCorrer()
        assertEquals(emptyList<String>(), passos)

        ligado.value = true
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("1", "2", "3"), passos.filter { it.startsWith("envia") }.map { it.takeLast(1) })
        assertEquals(emptyList<Alteracao>(), fila.value)
    }

    @Test
    fun `se o servidor recusar espera e tenta a mesma sem a saltar`() = runBlocking {
        var falhas = 2
        val envio = comecar {
            passos += "envia ${it.id}"
            if (falhas-- > 0) throw IOException()
        }
        deixarCorrer()
        envio.cancel()

        assertEquals(
            listOf("envia 1", "espera", "envia 1", "espera", "envia 1", "confirma 1", "envia 2"),
            passos.take(7),
        )
    }

    @Test
    fun `uma alteracao nova na fila tambem e enviada`() = runBlocking {
        fila.value = emptyList()
        val envio = comecar { passos += "envia ${it.id}" }
        deixarCorrer()

        fila.value = listOf(alteracao("4"))
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("envia 4", "confirma 4"), passos)
    }

    @Test
    fun `uma lista presa nao prende as outras`() = runBlocking {
        val listas = MutableStateFlow(listOf("PRESA2"))
        val envio = launch(start = CoroutineStart.UNDISPATCHED) {
            enviarCadaLista(listas) { codigo ->
                passos += "envia $codigo"
                if (codigo == "PRESA2") awaitCancellation()
            }
        }
        deixarCorrer()

        listas.value = listOf("PRESA2", "NOVA23")
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("envia PRESA2", "envia NOVA23"), passos)
    }

    @Test
    fun `cada lista so tem um envio de cada vez`() = runBlocking {
        val listas = MutableStateFlow(listOf("ABC234"))
        val envio = launch(start = CoroutineStart.UNDISPATCHED) {
            enviarCadaLista(listas) { codigo ->
                passos += "envia $codigo"
                awaitCancellation()
            }
        }
        for (estado in listOf(emptyList(), listOf("ABC234"), listOf("ABC234", "XYZ234"))) {
            listas.value = estado
            deixarCorrer()
        }
        envio.cancel()

        assertEquals(listOf("envia ABC234", "envia XYZ234"), passos)
    }
}
