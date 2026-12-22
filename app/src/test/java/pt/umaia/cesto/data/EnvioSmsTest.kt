package pt.umaia.cesto.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.TipoAlteracao

class EnvioSmsTest {

    private fun alteracao(id: String) = Alteracao(
        id = id, codigo = "ABC234", produtoId = "p01", tipo = TipoAlteracao.MARCAR,
        autor = "uid-pessoa-1", autorNome = "Pessoa 1", hora = 1,
    )

    private val porEnviar = MutableStateFlow(listOf(alteracao("1")))
    private val semInternet = MutableStateFlow(false)
    private val passos = mutableListOf<String>()
    private var aoJuntar: () -> Unit = {}

    private fun CoroutineScope.comecar(correuBem: () -> Boolean = { true }): Job =
        launch(start = CoroutineStart.UNDISPATCHED) {
            enviarPorSms(
                porEnviar = porEnviar,
                semInternet = semInternet,
                enviar = { lote ->
                    passos += "envia " + lote.joinToString("+") { it.id }
                    correuBem().also { if (it) porEnviar.value = porEnviar.value - lote.toSet() }
                },
                juntarMais = {
                    yield()
                    aoJuntar()
                },
                esperar = {
                    passos += "espera"
                    yield()
                },
            )
        }

    private suspend fun deixarCorrer() = repeat(50) { yield() }

    @Test
    fun `com internet nao manda SMS e sem internet manda`() = runBlocking {
        val envio = comecar()
        deixarCorrer()
        assertEquals(emptyList<String>(), passos)

        semInternet.value = true
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("envia 1"), passos)
    }

    @Test
    fun `o que se faz logo a seguir vai no mesmo SMS`() = runBlocking {
        semInternet.value = true
        aoJuntar = { porEnviar.value = listOf(alteracao("1"), alteracao("2")).takeIf { passos.isEmpty() } ?: porEnviar.value }
        val envio = comecar()
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("envia 1+2"), passos)
    }

    @Test
    fun `se a internet voltar enquanto espera nao gasta um SMS`() = runBlocking {
        semInternet.value = true
        aoJuntar = { semInternet.value = false }
        val envio = comecar()
        deixarCorrer()
        envio.cancel()

        assertEquals(emptyList<String>(), passos)
    }

    @Test
    fun `se o SMS nao sair espera e tenta outra vez`() = runBlocking {
        semInternet.value = true
        var falhas = 2
        val envio = comecar { falhas-- <= 0 }
        deixarCorrer()
        envio.cancel()

        assertEquals(listOf("envia 1", "espera", "envia 1", "espera", "envia 1"), passos)
    }
}
