package pt.umaia.cesto.ui.lista

import org.junit.Assert.assertEquals
import org.junit.Test
import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.ItemLista

class TextosTest {

    @Test
    fun `cada estado de envio tem o texto do Figma`() {
        val membros = listOf("Pessoa 1")

        assertEquals("Só no teu telemóvel", textoDaEntrega(Entrega.SO_AQUI, membros))
        assertEquals("Chegou ao servidor", textoDaEntrega(Entrega.NO_SERVIDOR, membros))
        assertEquals("Já chegou à Pessoa 1", textoDaEntrega(Entrega.NO_OUTRO, membros))
        assertEquals("Enviado por SMS", textoDaEntrega(Entrega.SMS_ENVIADO, membros))
        assertEquals("Já chegou por SMS", textoDaEntrega(Entrega.NO_OUTRO_POR_SMS, membros))
        assertEquals("Veio por SMS", textoDaEntrega(Entrega.VEIO_POR_SMS, membros))
    }

    @Test
    fun `com mais pessoas na lista ou sem nomes nao diz quem`() {
        assertEquals("Já chegou a outra pessoa", textoDaEntrega(Entrega.NO_OUTRO, listOf("Pessoa 1", "Pessoa 3")))
        assertEquals("Já chegou a outra pessoa", textoDaEntrega(Entrega.NO_OUTRO, emptyList()))
    }

    @Test
    fun `o aviso a dobrar diz com quem`() {
        assertEquals(
            "Tu e a Pessoa 1 puseram este produto no carrinho sem rede. " +
                "A app juntou as duas marcações para não se perder nenhuma.",
            mensagemADobrar(listOf("Pessoa 1")),
        )
        assertEquals(
            "Tu, a Pessoa 1 e a Pessoa 3 puseram este produto no carrinho sem rede. " +
                "A app juntou as marcações para não se perder nenhuma.",
            mensagemADobrar(listOf("Pessoa 1", "Pessoa 3")),
        )
    }

    @Test
    fun `depois de aceitar o aviso passa ao produto seguinte`() {
        fun item(id: String) = ItemLista("ABC234", id, id, "🛒", 1.0, 1, "eu", "Pessoa 2")
        fun dobrado(vararg ids: String) = EstadoDoItem(null, ids.toList(), true, listOf("Pessoa 1"))
        val estado = ListaEstado(
            itens = listOf(item("p01"), item("p02"), item("p03")),
            estados = mapOf(
                "p01" to EstadoDoItem(Entrega.NO_OUTRO, listOf("A"), true, emptyList()),
                "p02" to dobrado("B", "C"),
                "p03" to dobrado("D", "E"),
            ),
        )

        assertEquals("p02", estado.aDobrar?.produtoId)
        val aceite = estado.copy(avisosAceites = setOf(estado.estados.getValue("p02").aviso.orEmpty()))
        assertEquals("p03", aceite.aDobrar?.produtoId)
        assertEquals(null, ListaEstado().aDobrar)
    }

    @Test
    fun `antes de saber se ha internet o ecra nao diz nada`() {
        assertEquals(null, textoDaLigacao(ListaEstado()))
        assertEquals("online", textoDaLigacao(ListaEstado(online = true)))
        assertEquals("sem internet", textoDaLigacao(ListaEstado(online = false)))
        assertEquals("sem dados · SMS", textoDaLigacao(ListaEstado(online = false, smsPronto = true)))
    }
}