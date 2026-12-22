package pt.umaia.cesto.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Chegada
import pt.umaia.cesto.data.model.NaFila
import pt.umaia.cesto.data.model.Sms
import pt.umaia.cesto.data.model.TipoAlteracao

private const val FICHEIRO = "teste.db"

@RunWith(AndroidJUnit4::class)
class BaseDadosTest {

    private val contexto: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val base = Room.databaseBuilder(contexto, BaseDados::class.java, FICHEIRO)
        .addMigrations(DE_1_PARA_2, DE_2_PARA_3)
        .build()
    private val fila = base.fila()

    @After
    fun fechar() {
        base.close()
        contexto.deleteDatabase(FICHEIRO)
    }

    private fun linha(id: String, chegada: Chegada = Chegada.NO_TELEMOVEL, vistos: List<String> = emptyList()) = NaFila(
        alteracao = Alteracao(
            id = id, codigo = "ABC234", produtoId = "p01", tipo = TipoAlteracao.DESMARCAR,
            autor = "uid-pessoa-1", autorNome = "Pessoa 1", hora = 5, vistos = vistos,
        ),
        chegada = chegada,
    )

    private suspend fun chegadaDe(id: String) = fila.daLista("ABC234").first().single { it.alteracao.id == id }.chegada

    @Test
    fun aListaDaVersao1ContinuaLaDepoisDeAtualizar() = runBlocking {
        contexto.deleteDatabase(FICHEIRO)
        contexto.openOrCreateDatabase(FICHEIRO, Context.MODE_PRIVATE, null).use { antiga ->
            antiga.execSQL(
                "CREATE TABLE itens (codigo TEXT NOT NULL, produtoId TEXT NOT NULL, nome TEXT NOT NULL, " +
                    "emoji TEXT NOT NULL, preco REAL NOT NULL, quantidade INTEGER NOT NULL, " +
                    "apanhadoPor TEXT, apanhadoNome TEXT, PRIMARY KEY(codigo, produtoId))"
            )
            antiga.execSQL("INSERT INTO itens VALUES ('ABC234', 'p01', 'Leite', '🥛', 0.89, 2, NULL, NULL)")
            antiga.version = 1
        }

        assertEquals(2, base.itens().um("ABC234", "p01")?.quantidade)
        fila.guardar(listOf(linha("AAAAAAAA")))
        assertEquals(1, fila.daLista("ABC234").first().size)
    }

    @Test
    fun aFilaDaVersao2ContinuaLaDepoisDeAtualizar() = runBlocking {
        contexto.deleteDatabase(FICHEIRO)
        contexto.openOrCreateDatabase(FICHEIRO, Context.MODE_PRIVATE, null).use { antiga ->
            antiga.execSQL(
                "CREATE TABLE itens (codigo TEXT NOT NULL, produtoId TEXT NOT NULL, nome TEXT NOT NULL, " +
                    "emoji TEXT NOT NULL, preco REAL NOT NULL, quantidade INTEGER NOT NULL, " +
                    "apanhadoPor TEXT, apanhadoNome TEXT, PRIMARY KEY(codigo, produtoId))"
            )
            antiga.execSQL(
                "CREATE TABLE fila (ordem INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, chegada TEXT NOT NULL, " +
                    "id TEXT NOT NULL, codigo TEXT NOT NULL, produtoId TEXT NOT NULL, tipo TEXT NOT NULL, " +
                    "autor TEXT NOT NULL, autorNome TEXT NOT NULL, hora INTEGER NOT NULL, nome TEXT NOT NULL, " +
                    "emoji TEXT NOT NULL, preco REAL NOT NULL, quantidade INTEGER NOT NULL, vistos TEXT NOT NULL)"
            )
            antiga.execSQL("CREATE UNIQUE INDEX index_fila_codigo_id ON fila (codigo, id)")
            antiga.execSQL(
                "INSERT INTO fila VALUES (7, 'NO_TELEMOVEL', 'AAAAAAAA', 'ABC234', 'p01', 'DESMARCAR', " +
                    "'uid-pessoa-1', 'Pessoa 1', 5, '', '', 0, 0, '')"
            )
            antiga.version = 2
        }

        assertEquals(listOf(linha("AAAAAAAA").copy(ordem = 7)), fila.daLista("ABC234").first())
    }

    @Test
    fun porSmsSoVaiOQueAindaNaoFoiPorLadoNenhum() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA"), linha("BBBBBBBB"), linha("CCCCCCCC", Chegada.NO_SERVIDOR)))

        fila.saiuPorSms("ABC234", listOf("AAAAAAAA"))

        assertEquals(listOf("BBBBBBBB"), fila.porEnviarPorSms("ABC234").first().map { it.alteracao.id })
        assertEquals("AAAAAAAA", fila.maisAntigaPorEnviar("ABC234").first()?.alteracao?.id)
    }

    @Test
    fun oReciboPorSmsSoContaParaAsMinhasEUmaVez() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA")))
        fila.saiuPorSms("ABC234", listOf("AAAAAAAA"))

        assertEquals(0, fila.chegouPorSms("ABC234", "uid-pessoa-2", listOf("AAAAAAAA")))
        assertEquals(1, fila.chegouPorSms("ABC234", "uid-pessoa-1", listOf("AAAAAAAA", "ZZZZZZZZ")))
        assertEquals(0, fila.chegouPorSms("ABC234", "uid-pessoa-1", listOf("AAAAAAAA")))
        fila.saiuPorSms("ABC234", listOf("AAAAAAAA"))
        assertEquals(Sms.CHEGOU, fila.daLista("ABC234").first().single().sms)
    }

    @Test
    fun aFilaGuardaAAlteracaoInteiraEDevolveAPorOrdem() = runBlocking {
        fila.guardar(listOf(linha("BBBBBBBB", vistos = listOf("CCCCCCCC", "DDDDDDDD"))))
        fila.guardar(listOf(linha("AAAAAAAA")))

        val guardadas = fila.daLista("ABC234").first().map { it.alteracao }

        assertEquals(
            listOf(linha("BBBBBBBB", vistos = listOf("CCCCCCCC", "DDDDDDDD")).alteracao, linha("AAAAAAAA").alteracao),
            guardadas,
        )
    }

    @Test
    fun aMaisAntigaPorEnviarSaltaAsQueJaChegaramAoServidor() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA"), linha("BBBBBBBB")))

        fila.chegouAoServidor("ABC234", "AAAAAAAA")
        assertEquals(listOf("ABC234"), fila.listasPorEnviar().first())
        assertEquals("BBBBBBBB", fila.maisAntigaPorEnviar("ABC234").first()?.alteracao?.id)

        fila.chegouAoServidor("ABC234", "BBBBBBBB")
        assertNull(fila.maisAntigaPorEnviar("ABC234").first())
        assertEquals(emptyList<String>(), fila.listasPorEnviar().first())
    }

    @Test
    fun oEstadoNuncaAndaParaTras() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA")))
        fila.chegouAoOutro("ABC234", "AAAAAAAA")

        fila.chegouAoServidor("ABC234", "AAAAAAAA")

        assertEquals(Chegada.NO_OUTRO, chegadaDe("AAAAAAAA"))
        assertEquals(emptyList<String>(), fila.porConfirmar("ABC234"))
    }

    @Test
    fun umaAlteracaoRepetidaNaoEntraOutraVezNemMudaOEstado() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA")))

        val linhas = fila.guardar(listOf(linha("AAAAAAAA", Chegada.NO_OUTRO), linha("BBBBBBBB")))

        assertEquals(-1L, linhas[0])
        assertEquals(2, fila.daLista("ABC234").first().size)
        assertEquals(Chegada.NO_TELEMOVEL, chegadaDe("AAAAAAAA"))
    }

    @Test
    fun sairDaListaNaoApagaOQueAindaNaoFoiEnviado() = runBlocking {
        fila.guardar(listOf(linha("AAAAAAAA"), linha("BBBBBBBB", Chegada.NO_OUTRO)))

        fila.apagarEnviadas("ABC234")

        assertEquals(listOf("AAAAAAAA"), fila.daLista("ABC234").first().map { it.alteracao.id })
    }
}
