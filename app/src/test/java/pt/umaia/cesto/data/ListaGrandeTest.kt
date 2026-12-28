package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.TipoAlteracao
import kotlin.random.Random

class ListaGrandeTest {

    private val p1 = "uidDaPessoa1"
    private val p2 = "uidDaPessoa2"

    private fun id(n: Int, tipo: Char) = tipo + (0..6).map { LETRAS[(n shr (it * 5)) and 31] }.joinToString("")

    private fun juntou(n: Int) = Alteracao(
        id = id(n, 'A'), codigo = "ABC234", produtoId = "x" + id(n, 'X').takeLast(7).take(6), tipo = TipoAlteracao.ADICIONAR,
        autor = p1, autorNome = "Pessoa 1", hora = 1_000L + n, nome = "Artigo $n", preco = 1.0, quantidade = 1 + n % 4,
    )

    private val juntos = (1..300).map(::juntou)

    // a pessoa 2 apanha um em cada três e tira um em cada cinco; os 20 que apanhou e tirou ao mesmo tempo ficam
    private val tudo: List<Alteracao> = juntos + juntar(juntos).flatMapIndexed { n, item ->
        listOfNotNull(
            marcacao(item, "ABC234", p2, "Pessoa 2", id(n, 'M'), 5_000L + n).takeIf { n % 3 == 0 },
            remocao(item, "ABC234", p2, "Pessoa 2", id(n, 'R'), 9_000L + n).takeIf { n % 5 == 1 },
        )
    }

    @Test
    fun `300 produtos chegam por qualquer ordem e a lista fica igual`() {
        val certa = juntar(tudo)
        assertEquals(260, certa.size)
        repeat(20) { vez -> assertEquals(certa, juntar(tudo.shuffled(Random(vez)))) }
    }

    @Test
    fun `receber tudo duas vezes nao muda nada`() {
        assertEquals(juntar(tudo), juntar(tudo + tudo))
    }

    @Test
    fun `100 artigos sem rede cabem em varios SMS e chegam todos`() {
        var faltam = juntos.take(100)
        val chegaram = mutableListOf<Alteracao>()
        while (faltam.isNotEmpty()) {
            val sms = escreverAlteracoes("ABC234", p1, faltam, "chave", "codigo-app0", emptyMap())!!
            assertTrue(sms.texto.toByteArray().size <= 140)
            chegaram += lerSms(sms.texto, "ABC234", "chave")!!.alteracoes
            faltam = faltam.filter { it.id !in sms.ids }
        }
        assertEquals(juntos.take(100).map { it.nome to it.quantidade }, chegaram.map { it.nome to it.quantidade })
    }
}
