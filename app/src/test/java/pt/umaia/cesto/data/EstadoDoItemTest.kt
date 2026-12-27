package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Chegada
import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.NaFila
import pt.umaia.cesto.data.model.Sms
import pt.umaia.cesto.data.model.TipoAlteracao

class EstadoDoItemTest {

    private val eu = "uid-pessoa-2"
    private val outra = "uid-pessoa-1"
    private var ordem = 0L

    private fun linha(
        tipo: TipoAlteracao, autor: String, chegada: Chegada, vistos: List<String> = emptyList(), produto: String = "p01",
    ): NaFila {
        ordem++
        return NaFila(
            ordem = ordem,
            alteracao = Alteracao(
                id = "ID$ordem", codigo = "ABC234", produtoId = produto, tipo = tipo, autor = autor,
                autorNome = if (autor == eu) "Pessoa 2" else "Pessoa 1", hora = 100, nome = "Leite",
                emoji = "🥛", preco = 0.89, quantidade = 1, vistos = vistos,
            ),
            chegada = chegada,
        )
    }

    private val daOutra = linha(TipoAlteracao.ADICIONAR, outra, Chegada.NO_OUTRO)

    private fun estado(vararg linhas: NaFila): EstadoDoItem =
        verLista(linhas.toList(), "ABC234", eu).estados.getValue("p01")

    @Test
    fun `a minha marcacao mostra ate onde chegou`() {
        val esperado = mapOf(
            Chegada.NO_TELEMOVEL to Entrega.SO_AQUI,
            Chegada.NO_SERVIDOR to Entrega.NO_SERVIDOR,
            Chegada.NO_OUTRO to Entrega.NO_OUTRO,
        )
        for (chegada in Chegada.entries) {
            assertEquals(esperado[chegada], estado(daOutra, linha(TipoAlteracao.MARCAR, eu, chegada)).entrega)
        }
    }

    @Test
    fun `o que so a outra pessoa mexeu nao tem estado de envio`() {
        assertNull(estado(daOutra).entrega)
        assertNull(estado(daOutra, linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO)).entrega)
    }

    @Test
    fun `um produto que acrescentei mostra o estado so ate chegar ao outro`() {
        assertEquals(Entrega.SO_AQUI, estado(linha(TipoAlteracao.ADICIONAR, eu, Chegada.NO_TELEMOVEL)).entrega)
        assertEquals(Entrega.NO_SERVIDOR, estado(linha(TipoAlteracao.ADICIONAR, eu, Chegada.NO_SERVIDOR)).entrega)
        assertNull(estado(linha(TipoAlteracao.ADICIONAR, eu, Chegada.NO_OUTRO)).entrega)
    }

    @Test
    fun `conta a minha alteracao mais recente`() {
        val marcar = linha(TipoAlteracao.MARCAR, eu, Chegada.NO_OUTRO)
        val desmarcar = linha(TipoAlteracao.DESMARCAR, eu, Chegada.NO_TELEMOVEL, vistos = listOf(marcar.alteracao.id))

        assertEquals(Entrega.SO_AQUI, estado(daOutra, marcar, desmarcar).entrega)
    }

    @Test
    fun `os dois com o produto no carrinho da aviso a dobrar com o nome do outro`() {
        val dobrado = estado(
            daOutra,
            linha(TipoAlteracao.MARCAR, eu, Chegada.NO_OUTRO),
            linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO),
        )

        assertTrue(dobrado.aDobrar)
        assertEquals(listOf("Pessoa 1"), dobrado.outros)
        assertNotNull(dobrado.aviso)
        assertNull(dobrado.entrega)
    }

    @Test
    fun `so um com o produto no carrinho nao da aviso`() {
        for (autor in listOf(eu, outra)) {
            val simples = estado(daOutra, linha(TipoAlteracao.MARCAR, autor, Chegada.NO_OUTRO))
            assertFalse(simples.aDobrar)
            assertNull(simples.aviso)
        }
    }

    @Test
    fun `quem nao tem o produto no carrinho ve a dobrar mas nao decide`() {
        val dobrado = estado(
            daOutra,
            linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO),
            linha(TipoAlteracao.MARCAR, "uid-pessoa-3", Chegada.NO_OUTRO),
        )

        assertTrue(dobrado.aDobrar)
        assertNull(dobrado.aviso)
    }

    @Test
    fun `se pedem mais a lista mostra o produto por apanhar e diz quantos faltam`() {
        val minha = linha(TipoAlteracao.MARCAR, eu, Chegada.NO_OUTRO)
        val pedeMais = linha(TipoAlteracao.ADICIONAR, outra, Chegada.NO_OUTRO)
        val lista = verLista(listOf(daOutra, minha, pedeMais), "ABC234", eu)

        assertFalse(lista.itens.single().apanhado)
        assertEquals(1, lista.estados.getValue("p01").faltam)
        assertNull(lista.estados.getValue("p01").aviso)
        assertEquals(0, estado(daOutra, minha).faltam)
        assertEquals(0, estado(daOutra).faltam)
    }

    @Test
    fun `o aviso so muda se houver marcacoes novas`() {
        val minha = linha(TipoAlteracao.MARCAR, eu, Chegada.NO_SERVIDOR)
        val dela = linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO)
        val nova = linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO)

        val aviso = estado(daOutra, minha, dela).aviso
        assertNotNull(aviso)
        assertEquals(aviso, estado(daOutra, dela, minha.copy(chegada = Chegada.NO_OUTRO)).aviso)
        assertNotEquals(aviso, estado(daOutra, minha, nova).aviso)
    }

    @Test
    fun `cada produto tem o seu estado e a lista vem junta`() {
        val lista = verLista(
            listOf(daOutra, linha(TipoAlteracao.ADICIONAR, eu, Chegada.NO_SERVIDOR, produto = "p02")), "ABC234", eu,
        )

        assertEquals(listOf("p01", "p02"), lista.itens.map { it.produtoId })
        assertNull(lista.estados.getValue("p01").entrega)
        assertEquals(Entrega.NO_SERVIDOR, lista.estados.getValue("p02").entrega)
    }

    @Test
    fun `por SMS mostra que foi enviado e depois que chegou`() {
        val minha = linha(TipoAlteracao.MARCAR, eu, Chegada.NO_TELEMOVEL)

        assertEquals(Entrega.SMS_ENVIADO, estado(daOutra, minha.copy(sms = Sms.ENVIADO)).entrega)
        assertEquals(Entrega.NO_OUTRO_POR_SMS, estado(daOutra, minha.copy(sms = Sms.CHEGOU)).entrega)
    }

    @Test
    fun `quando a internet volta o que chegou por SMS continua a dizer SMS`() {
        val minha = linha(TipoAlteracao.MARCAR, eu, Chegada.NO_SERVIDOR)

        assertEquals(Entrega.NO_OUTRO_POR_SMS, estado(daOutra, minha.copy(sms = Sms.CHEGOU)).entrega)
        assertEquals(Entrega.NO_SERVIDOR, estado(daOutra, minha.copy(sms = Sms.ENVIADO)).entrega)
        assertEquals(
            Entrega.NO_OUTRO,
            estado(daOutra, minha.copy(sms = Sms.ENVIADO, chegada = Chegada.NO_OUTRO)).entrega,
        )
    }

    @Test
    fun `o que a outra pessoa mandou por SMS diz que veio por SMS`() {
        val porSms = linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO).copy(sms = Sms.CHEGOU)

        assertEquals(Entrega.VEIO_POR_SMS, estado(daOutra, porSms).entrega)
        assertNull(estado(daOutra, porSms, linha(TipoAlteracao.MARCAR, outra, Chegada.NO_OUTRO)).entrega)
        assertEquals(
            Entrega.SO_AQUI,
            estado(daOutra, porSms, linha(TipoAlteracao.MARCAR, eu, Chegada.NO_TELEMOVEL)).entrega,
        )
    }
}
