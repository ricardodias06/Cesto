package pt.umaia.cesto.ui.lista

import org.junit.Assert.assertEquals
import org.junit.Test
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.util.formatarPreco

class TotalTest {

    private fun item(produto: String, preco: Double, quantidade: Int, apanhadoPor: String? = null) =
        ItemLista(
            codigo = "ABC234", produtoId = produto, nome = produto, emoji = "🛒",
            preco = preco, quantidade = quantidade, apanhadoPor = apanhadoPor,
        )

    @Test
    fun `uma lista vazia tem total zero`() {
        val estado = ListaEstado()

        assertEquals(0.0, estado.total, 0.0)
        assertEquals(0, estado.noCarrinho)
    }

    @Test
    fun `o total soma o preco vezes a quantidade de cada produto`() {
        val estado = ListaEstado(itens = listOf(
            item("p01", preco = 1.29, quantidade = 2),
            item("p05", preco = 0.10, quantidade = 3),
        ))

        assertEquals(2.88, estado.total, 0.001)
        assertEquals("2,88 €", formatarPreco(estado.total))
    }

    @Test
    fun `o total conta tambem o que ja esta no carrinho`() {
        val estado = ListaEstado(itens = listOf(
            item("p01", preco = 1.00, quantidade = 1, apanhadoPor = "uid-pessoa-1"),
            item("p05", preco = 2.00, quantidade = 1),
        ))

        assertEquals(3.0, estado.total, 0.001)
        assertEquals(1, estado.noCarrinho)
    }

    @Test
    fun `o resumo diz quantos nao tem preco`() {
        val itens = listOf(item("p01", 1.0, 1, "eu"), item("p05", 2.0, 1), item("xABC234", 0.0, 3))

        assertEquals("1 de 3 no carrinho, 1 sem preço", textoDoResumo(ListaEstado(itens = itens)))
        assertEquals("1 de 2 no carrinho", textoDoResumo(ListaEstado(itens = itens.take(2))))
        assertEquals("Sem produtos", textoDoResumo(ListaEstado()))
        assertEquals(3.0, ListaEstado(itens = itens).total, 0.001)
    }
}
